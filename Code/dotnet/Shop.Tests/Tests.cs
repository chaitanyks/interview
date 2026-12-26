using System.Collections.Concurrent;
using System.Globalization;
using System.Net;
using System.Net.Http.Json;
using System.Text.Json;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.AspNetCore.TestHost;
using Microsoft.Data.Sqlite;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Diagnostics;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.DependencyInjection.Extensions;
using Microsoft.Extensions.Logging.Abstractions;
using Shop;
using Xunit;

public sealed class Counter : DbCommandInterceptor
{
    public ConcurrentQueue<string> Sql = new();
    public override ValueTask<InterceptionResult<System.Data.Common.DbDataReader>> ReaderExecutingAsync(System.Data.Common.DbCommand c, CommandEventData e, InterceptionResult<System.Data.Common.DbDataReader> r, CancellationToken t = default) { Sql.Enqueue(c.CommandText); return base.ReaderExecutingAsync(c, e, r, t); }
}
public sealed class FakePrices : HttpMessageHandler
{
    public int Calls;
    protected override Task<HttpResponseMessage> SendAsync(HttpRequestMessage q, CancellationToken t)
    {
        Interlocked.Increment(ref Calls); var product = Uri.UnescapeDataString(q.RequestUri!.Segments[^1]);
        return Task.FromResult(product == "ghost" ? new HttpResponseMessage(HttpStatusCode.NotFound) : new HttpResponseMessage(HttpStatusCode.OK) { Content = JsonContent.Create(new { cents = product == "pen" ? 200 : 1500 }) });
    }
}
public sealed class App(string environment = "Development") : WebApplicationFactory<Program>
{
    public readonly Counter Counter = new(); public readonly FakePrices Prices = new(); private readonly string file = Path.GetTempFileName();
    protected override void ConfigureWebHost(IWebHostBuilder b) => b.UseEnvironment(environment).ConfigureTestServices(s =>
    {
        s.RemoveAll<DbContextOptions<ShopDb>>(); s.RemoveAll<Microsoft.EntityFrameworkCore.Infrastructure.IDbContextOptionsConfiguration<ShopDb>>();
        s.AddDbContext<ShopDb>(o => o.UseSqlite($"Data Source={file}").AddInterceptors(Counter));
        s.AddHttpClient<PriceClient>().ConfigurePrimaryHttpMessageHandler(() => Prices);
    });
    protected override Microsoft.Extensions.Hosting.IHost CreateHost(Microsoft.Extensions.Hosting.IHostBuilder b) { var h = base.CreateHost(b); using var s = h.Services.CreateScope(); s.ServiceProvider.GetRequiredService<ShopDb>().Database.EnsureCreated(); return h; }
}

public class ApiTests
{
    private static HttpRequestMessage Post(object body, string? key) { var r = new HttpRequestMessage(HttpMethod.Post, "/v1/orders") { Content = JsonContent.Create(body) }; if (key != null) r.Headers.Add("Idempotency-Key", key); return r; }
    private static object Body(int pieces = 2, string product = "pen", string customer = "c1") => new { customerId = customer, items = new[] { new { product, pieces }, new { product = "mug", pieces = 1 } } };

    [Fact] public async Task CreatesOnceAndReads()
    {
        using var app = new App(); var http = app.CreateClient();
        var a = await http.SendAsync(Post(Body(), "k1")); Assert.Equal(HttpStatusCode.Created, a.StatusCode); var id = (await a.Content.ReadFromJsonAsync<JsonElement>()).GetProperty("id").GetGuid(); Assert.Equal($"/v1/orders/{id}", a.Headers.Location!.ToString());
        app.Counter.Sql.Clear(); var view = await http.GetFromJsonAsync<OrderView>($"/v1/orders/{id}"); Assert.Equal(new OrderView(id, "new", 2 * 200 + 1500), view); Assert.Single(app.Counter.Sql);
        var b = await http.SendAsync(Post(Body(), "k1")); Assert.Equal(HttpStatusCode.OK, b.StatusCode); Assert.Equal(id, (await b.Content.ReadFromJsonAsync<JsonElement>()).GetProperty("id").GetGuid());
        var c = await http.SendAsync(Post(Body(customer: "c2"), "k1")); Assert.Equal(HttpStatusCode.Created, c.StatusCode);
        var many = await Task.WhenAll(Enumerable.Range(0, 12).Select(_ => http.SendAsync(Post(Body(), "race")))); Assert.Equal(1, many.Count(x => x.StatusCode == HttpStatusCode.Created)); Assert.Equal(11, many.Count(x => x.StatusCode == HttpStatusCode.OK));
        Assert.Equal(HttpStatusCode.NotFound, (await http.GetAsync($"/v1/orders/{Guid.NewGuid()}")).StatusCode);
    }
    [Theory, InlineData("Development"), InlineData("Production")] public async Task RefusesBadInput(string environment)
    {
        using var app = new App(environment); var http = app.CreateClient();
        var bad = await http.SendAsync(Post(Body(pieces: 0), "k")); Assert.Equal(HttpStatusCode.BadRequest, bad.StatusCode); Assert.Equal("application/problem+json", bad.Content.Headers.ContentType!.MediaType); Assert.Contains("Pieces", await bad.Content.ReadAsStringAsync()); Assert.Equal(0, app.Prices.Calls);
        Assert.Equal(HttpStatusCode.BadRequest, (await http.SendAsync(Post(new { customerId = "c", items = Array.Empty<object>() }, "k"))).StatusCode);
        Assert.Equal(HttpStatusCode.BadRequest, (await http.SendAsync(Post(Body(), null))).StatusCode);
        Assert.Equal(HttpStatusCode.UnprocessableEntity, (await http.SendAsync(Post(Body(product: "ghost"), "k"))).StatusCode);
    }
    [Fact] public async Task Cancels()
    {
        using var app = new App(); var http = app.CreateClient(); var id = (await (await http.SendAsync(Post(Body(), "k"))).Content.ReadFromJsonAsync<JsonElement>()).GetProperty("id").GetGuid();
        Assert.Equal(HttpStatusCode.NoContent, (await http.PostAsync($"/v1/orders/{id}/cancel", null)).StatusCode); Assert.Equal(HttpStatusCode.NoContent, (await http.PostAsync($"/v1/orders/{id}/cancel", null)).StatusCode);
        Assert.Equal("cancelled", (await http.GetFromJsonAsync<OrderView>($"/v1/orders/{id}"))!.Status); Assert.Equal(HttpStatusCode.NotFound, (await http.PostAsync($"/v1/orders/{Guid.NewGuid()}/cancel", null)).StatusCode);
        using var s1 = app.Services.CreateScope(); using var s2 = app.Services.CreateScope(); var d1 = s1.ServiceProvider.GetRequiredService<ShopDb>(); var d2 = s2.ServiceProvider.GetRequiredService<ShopDb>();
        var o1 = await d1.Orders.SingleAsync(o => o.Id == id); var o2 = await d2.Orders.SingleAsync(o => o.Id == id); o1.Cancel(); await d1.SaveChangesAsync(); o2.Cancel(); await Assert.ThrowsAsync<DbUpdateConcurrencyException>(() => d2.SaveChangesAsync());
        await d1.Database.ExecuteSqlAsync($"UPDATE Orders SET Status = 'sent' WHERE Id = {id}"); Assert.Equal(HttpStatusCode.Conflict, (await http.PostAsync($"/v1/orders/{id}/cancel", null)).StatusCode);
    }
    [Fact] public async Task NPlusOneAndTracking()
    {
        using var app = new App(); var http = app.CreateClient(); for (int i = 0; i < 5; i++) await http.SendAsync(Post(Body(), "k" + i));
        using var s = app.Services.CreateScope(); var db = s.ServiceProvider.GetRequiredService<ShopDb>();
        app.Counter.Sql.Clear(); foreach (var o in await db.Orders.AsNoTracking().ToListAsync()) await db.Entry(db.Attach(o).Entity).Collection(x => x.Items).LoadAsync(); Assert.Equal(6, app.Counter.Sql.Count);
        db.ChangeTracker.Clear(); app.Counter.Sql.Clear(); Assert.Equal(5, (await db.Orders.Include(o => o.Items).ToListAsync()).Count); Assert.Single(app.Counter.Sql);
        db.ChangeTracker.Clear(); Assert.Equal(5, await db.Orders.Where(o => o.Status == "new").ExecuteUpdateAsync(u => u.SetProperty(o => o.Status, "sent")));
        var evil = "x' OR '1'='1"; Assert.Empty(await db.Orders.FromSql($"SELECT * FROM Orders WHERE CustomerId = {evil}").ToListAsync());
        Assert.Empty(await db.Orders.Where(o => o.Items.Count == 99).ToListAsync());
    }
}

public class BasicsTests
{
    [Fact] public void MoneyAndPatterns()
    {
        Assert.Equal(new Money(300, "INR"), new Money(100, "INR") + new Money(200, "INR")); Assert.Throws<InvalidOperationException>(() => new Money(1, "INR") + new Money(1, "EUR")); Assert.Throws<OverflowException>(() => new Money(long.MaxValue, "INR") + new Money(1, "INR"));
        Assert.Equal("This card has expired", Payments.Describe(new Card("1234", 2025), 2026)); Assert.Equal("Card ending in 1234", Payments.Describe(new Card("1234", 2026), 2026)); Assert.Equal("UPI a@b", Payments.Describe(new Upi("a@b"), 2026)); Assert.Throws<ArgumentOutOfRangeException>(() => Payments.Describe(new Upi(""), 2026));
    }
    [Fact] public async Task LimitedWork()
    {
        int now = 0, most = 0, started = 0;
        var r = await Work.SelectAsync(Enumerable.Range(0, 40).ToList(), 5, async (i, ct) => { most = Math.Max(most, Interlocked.Increment(ref now)); await Task.Delay(40 - i, ct); Interlocked.Decrement(ref now); return i * i; }, default);
        Assert.Equal(Enumerable.Range(0, 40).Select(i => i * i), r); Assert.InRange(most, 2, 5);
        await Assert.ThrowsAsync<InvalidOperationException>(() => Work.SelectAsync(Enumerable.Range(0, 100).ToList(), 2, async (i, ct) => { Interlocked.Increment(ref started); await Task.Delay(5, ct); if (i == 3) throw new InvalidOperationException(); return i; }, default)); Assert.True(started < 20, $"{started} started");
        using var stop = new CancellationTokenSource(30); await Assert.ThrowsAnyAsync<OperationCanceledException>(() => Work.SelectAsync(Enumerable.Range(0, 100).ToList(), 2, async (i, ct) => { await Task.Delay(20, ct); return i; }, stop.Token));
        Assert.Empty(await Work.SelectAsync(new List<int>(), 3, (i, ct) => Task.FromResult(i), default));
    }
    [Fact] public async Task Cache()
    {
        int loads = 0; bool fail = false; var c = new LoadingCache<string, int>(async k => { Interlocked.Increment(ref loads); await Task.Delay(30); if (fail) throw new Exception("x"); return k.Length; });
        Assert.All(await Task.WhenAll(Enumerable.Range(0, 200).Select(_ => Task.Run(() => c.GetAsync("abc")))), v => Assert.Equal(3, v)); Assert.Equal(1, loads);
        fail = true; loads = 0; var all = Enumerable.Range(0, 50).Select(_ => c.GetAsync("bad")).ToList(); foreach (var a in all) await Assert.ThrowsAsync<Exception>(() => a); Assert.Equal(1, loads); fail = false; Assert.Equal(3, await c.GetAsync("bad")); Assert.Equal(2, loads);
        int n = 0; var sync = new LoadingCache<string, int>(k => ++n == 1 ? throw new FormatException() : Task.FromResult(7)); await Assert.ThrowsAsync<FormatException>(() => sync.GetAsync("a")); Assert.Equal(7, await sync.GetAsync("a"));
    }
    [Fact] public async Task Queue()
    {
        var sent = new ConcurrentBag<string>(); var q = new MailQueue(async m => { await Task.Delay(1); if (m.EndsWith('3')) throw new Exception("x"); sent.Add(m); }, NullLogger<MailQueue>.Instance);
        await q.StartAsync(default); for (int i = 0; i < 100; i++) await q.AddAsync("m" + i, default); for (int i = 0; i < 200 && sent.Count < 90; i++) await Task.Delay(20); Assert.Equal(90, sent.Count); await q.StopAsync(default);
        var full = new MailQueue(async _ => await Task.Delay(-1), NullLogger<MailQueue>.Instance); for (int i = 0; i < 1000; i++) await full.AddAsync("x", default); using var stop = new CancellationTokenSource(50); await Assert.ThrowsAnyAsync<OperationCanceledException>(async () => await full.AddAsync("one too many", stop.Token));
    }
    record Bag(List<int> Numbers); struct Point { public int X; } record Name(string First);
    [Fact] public async Task ClaimsInTheText()
    {
        Assert.NotEqual(new Bag([1]), new Bag([1])); Assert.Equal(new Name("a"), new Name("a"));
        var actions = new List<Func<int>>(); for (int i = 0; i < 3; i++) actions.Add(() => i); Assert.Equal([3, 3, 3], actions.Select(a => a())); actions.Clear(); foreach (var i in new[] { 0, 1, 2 }) actions.Add(() => i); Assert.Equal([0, 1, 2], actions.Select(a => a()));
        var list = new List<int> { 1, 2 }; var big = list.Where(x => x > 1); list.Add(3); Assert.Equal(2, big.Count());
        Assert.False(0.1 + 0.2 == 0.3); Assert.True(0.1m + 0.2m == 0.3m);
        Assert.Equal("t\u0131tle", "TITLE".ToLower(new CultureInfo("tr-TR"))); Assert.Equal(0, string.Compare("TITLE", "title", StringComparison.OrdinalIgnoreCase));
        var p = new Point { X = 1 }; var copy = p; copy.X = 5; Assert.Equal(1, p.X); var points = new List<Point> { p }; var first = points[0]; first.X = 9; Assert.Equal(1, points[0].X);
        var both = Task.WhenAll(Task.FromException(new FormatException()), Task.FromException(new ArgumentException())); await Assert.ThrowsAsync<FormatException>(() => both); Assert.Equal(2, both.Exception!.InnerExceptions.Count);
        var d = new Dictionary<int, int> { [1] = 1, [2] = 2 }; Assert.Throws<InvalidOperationException>(() => { foreach (var k in d.Keys) d[k + 10] = 0; });
        int calls = 0; IEnumerable<int> Lazy() { calls++; yield return 1; } var lazy = Lazy(); Assert.Equal(0, calls); _ = lazy.Count(); _ = lazy.ToList(); Assert.Equal(2, calls);
        var sw = System.Diagnostics.Stopwatch.StartNew(); await Task.Delay(120); await Task.Delay(120); var after = sw.ElapsedMilliseconds; sw.Restart(); await Task.WhenAll(Task.Delay(120), Task.Delay(120)); Assert.True(after > 220 && sw.ElapsedMilliseconds < 220, $"{after} {sw.ElapsedMilliseconds}");
        var pq = new PriorityQueue<string, int>(); pq.Enqueue("b", 2); pq.Enqueue("a", 1); Assert.Equal("a", pq.Dequeue()); var ss = new SortedSet<int> { 1, 5, 9 }; Assert.Equal(5, ss.GetViewBetween(2, 100).Min); Assert.Equal(~1, new List<int> { 1, 5, 9 }.BinarySearch(3));
        Assert.Equal(10, Environment.Version.Major);
        var services = new ServiceCollection(); services.AddScoped<Name>(_ => new Name("x")); services.AddSingleton<Holder>(); Assert.Throws<AggregateException>(() => services.BuildServiceProvider(new ServiceProviderOptions { ValidateScopes = true, ValidateOnBuild = true }));
    }
    sealed class Holder(Name n) { public Name N => n; }
}
