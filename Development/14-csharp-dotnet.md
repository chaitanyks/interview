# C# and .NET

> For teams that write C#: the language, `async`, a complete web service with a database, background work and tests. The code was built and tested on .NET 10. The quick questions are in part 12 of `6-quick-revision`.

**Contents**

- [1. Which version?](#1-which-version)
- [2. The language](#2-the-language)
  - [2.1 Copied or shared?](#21-copied-or-shared)
  - [2.2 Patterns](#22-patterns)
  - [2.3 Traps](#23-traps)
  - [2.4 Collections, next to C++ and Java](#24-collections-next-to-c-and-java)
- [3. Async](#3-async)
  - [3.1 What await really does](#31-what-await-really-does)
  - [3.2 Many calls with a limit](#32-many-calls-with-a-limit)
  - [3.3 Load once, although many ask](#33-load-once-although-many-ask)
- [4. A web service from start to finish](#4-a-web-service-from-start-to-finish)
  - [4.1 The data](#41-the-data)
  - [4.2 The start](#42-the-start)
  - [4.3 Reading](#43-reading)
  - [4.4 Creating, safe to repeat](#44-creating-safe-to-repeat)
  - [4.5 Changing, when two do it at once](#45-changing-when-two-do-it-at-once)
  - [4.6 How long does an object live?](#46-how-long-does-an-object-live)
- [5. The database with EF Core](#5-the-database-with-ef-core)
- [6. Work in the background](#6-work-in-the-background)
  - [6.1 Azure Functions](#61-azure-functions)
- [7. Tests](#7-tests)
- [8. "What do you do when...?"](#8-what-do-you-do-when)
- [9. Questions they ask](#9-questions-they-ask)
- [10. Practise: 90 minutes](#10-practise-90-minutes)

## 1. Which version?

| Version | Support | What to say |
| --- | --- | --- |
| .NET 8 | Ended in November 2026 | No more security fixes, so a service on it must move |
| **.NET 10** | Until November 2028 | The version with long support, with C# 14. Your choice for a new service |
| .NET 11 | Until November 2028 | The newest one, with short support. It ends on the same day |

**How to upgrade 40 services:** list them with their libraries. Move one that matters little, and write down what broke. Change the version in one shared file, build and test all of them in the pipeline. Then release in small groups and compare errors, speed and memory with the old version. Most of the work is in libraries and not in your code.

## 2. The language

### 2.1 Copied or shared?

| Kind | When you pass it on | Use it for |
| --- | --- | --- |
| `class` | Shared | Things with a life of their own: an order, a service |
| `struct` | Copied | Small values, up to about 16 to 32 bytes |
| `record` | Shared, but compared by its values | Messages, answers, settings |
| `readonly record struct` | Copied, and compared by its values | An amount of money, an id |

```csharp
public readonly record struct Money(long Cents, string Currency)
{
    public static Money operator +(Money a, Money b) => a.Currency == b.Currency
        ? a with { Cents = checked(a.Cents + b.Cents) }
        : throw new InvalidOperationException($"{a.Currency} and {b.Currency} don't add up");
}
```

Whole cents, and never `double`: `0.1 + 0.2 == 0.3` is false there. For prices with decimals, `decimal` is right too.

### 2.2 Patterns

```csharp
public abstract record Payment;
public sealed record Card(string Last4, int Year) : Payment;
public sealed record Upi(string Id) : Payment;

public static class Payments
{
    public static string Describe(Payment p, int thisYear) => p switch
    {
        Card { Year: var y } when y < thisYear => "This card has expired",
        Card { Last4: var last } => $"Card ending in {last}",
        Upi { Id: { Length: > 0 } id } => $"UPI {id}",
        _ => throw new ArgumentOutOfRangeException(nameof(p)),
    };
}
```

The branches are tried from top to bottom. That's why "expired" comes first.

### 2.3 Traps

| You write | What happens | Better |
| --- | --- | --- |
| `for (int i ...) actions.Add(() => i)` | All of them see the last `i` | Copy it into a variable in the loop. `foreach` is fine |
| `new Bag([1]) == new Bag([1])`, a record with a list | False. The lists are compared as objects | Compare the contents yourself |
| `var first = points[0]; first.X = 9;`, a struct | Changes only the copy | Make it a class, or put the new value back |
| `query.Count()`, then `query.ToList()` | The query runs twice | `ToList()` once, then use the list |
| `foreach (var k in map.Keys) map[k + 1] = 0` | "Collection was modified" | Walk through a copy: `map.Keys.ToList()` |
| `name.ToLower() == "title"` | Wrong in Turkey, where I becomes ı | `Equals(..., StringComparison.OrdinalIgnoreCase)` |
| `DateTime.Now` in a server | Local time, and it jumps twice a year | `DateTimeOffset.UtcNow`, or a `TimeProvider` for tests |

### 2.4 Collections, next to C++ and Java

| You need | C# | C++ | Java |
| --- | --- | --- | --- |
| List | `List<T>` | `vector` | `ArrayList` |
| Map, set | `Dictionary`, `HashSet` | `unordered_map`, `unordered_set` | `HashMap`, `HashSet` |
| Sorted | `SortedDictionary`, `SortedSet` | `map`, `set` | `TreeMap`, `TreeSet` |
| Heap | `PriorityQueue<T, P>`: the smallest first | `priority_queue`: the largest first | `PriorityQueue`: the smallest first |
| Queue, stack | `Queue`, `Stack` | `queue`, `stack` | `ArrayDeque` |

- **A sorted map can't answer "the next larger one"** quickly in C#. `SortedSet` can: `set.GetViewBetween(low, high).Min`.
- `list.BinarySearch(x)` gives the position. If it's missing, it gives `~place`, where it would belong.
- `TryGetValue` looks once. `ContainsKey` and then `[key]` looks twice.

## 3. Async

### 3.1 What `await` really does

The compiler cuts your method into pieces at each `await`. If the answer isn't there yet, the thread goes back to the pool and serves someone else. When the answer comes, any free thread goes on with the next piece. So **async doesn't make one request faster. It lets the same threads serve many more.**

| Mistake | What happens | Better |
| --- | --- | --- |
| `task.Result`, `task.Wait()` | A thread sleeps. Under load, the pool runs empty and nothing moves | `await` all the way up |
| `async void` | Nobody can catch the error, and it ends the process | `async Task` |
| `await a(); await b();`, and they don't need each other | You wait for the sum | Start both, then `await Task.WhenAll(...)` |
| `Task.WhenAll` over 10,000 calls | The other side falls over | A limit, see below |
| `_ = SendMailAsync()` in a request | If it fails, nobody notices. At a restart it's lost | A queue, see part 6 |
| `Task.Run` around database calls | A second thread for nothing | Only for long calculations |
| No `CancellationToken` | The work goes on although the user has left | Pass it to every call |

### 3.2 Many calls with a limit

```csharp
public static async Task<IReadOnlyList<TOut>> SelectAsync<TIn, TOut>(IReadOnlyList<TIn> items,
    int atOnce, Func<TIn, CancellationToken, Task<TOut>> work, CancellationToken stop)
{
    var results = new TOut[items.Count];                     // the same order as the items
    var how = new ParallelOptions { MaxDegreeOfParallelism = atOnce, CancellationToken = stop };
    await Parallel.ForAsync(0, items.Count, how,             // the first error stops the rest
        async (i, ct) => results[i] = await work(items[i], ct));
    return results;
}
```

### 3.3 Load once, although many ask

```csharp
public sealed class LoadingCache<TKey, TValue>(Func<TKey, Task<TValue>> load) where TKey : notnull
{
    private readonly ConcurrentDictionary<TKey, Lazy<Task<TValue>>> entries = new();

    public async Task<TValue> GetAsync(TKey key)
    {
        var entry = entries.GetOrAdd(key, k => new Lazy<Task<TValue>>(() => load(k))); // only once
        try { return await entry.Value; }
        catch
        {
            entries.TryRemove(KeyValuePair.Create(key, entry));  // only this one, not a newer one
            throw;
        }
    }
}
```

**Why** `Lazy`**?** `GetOrAdd` may call your function twice when two threads come at once, but only one result wins. With `Lazy`, the losing one never starts to load. This cache never forgets. In a service, use `HybridCache` or `IMemoryCache` with a time limit and a size.

## 4. A web service from start to finish

An order service with a few addresses. SQLite here, and any other database in real life.

### 4.1 The data

```csharp
public sealed class Order
{
    public Guid Id { get; init; } = Guid.CreateVersion7();     // sorted by time, good for the index
    public required string CustomerId { get; init; }
    public required string Key { get; init; }                    // against repeats
    public string Status { get; private set; } = "new";
    public int Version { get; private set; }
    public List<Item> Items { get; init; } = [];

    public bool Cancel()
    {
        if (Status == "sent") return false;
        (Status, Version) = ("cancelled", Version + 1);
        return true;
    }
}
public sealed class Item
{
    public int Id { get; private set; }
    public required string Product { get; init; }
    public required int Pieces { get; init; }
    public required long Cents { get; init; }                    // the price on that day
}

public sealed class ShopDb(DbContextOptions<ShopDb> options) : DbContext(options)
{
    public DbSet<Order> Orders => Set<Order>();

    protected override void OnModelCreating(ModelBuilder model) => model.Entity<Order>(order =>
    {
        order.HasIndex(o => new { o.CustomerId, o.Key }).IsUnique();
        order.Property(o => o.Version).IsConcurrencyToken(); // UPDATE ... WHERE Version = old one
    });
}
```

The setters are private, so the only way to cancel an order is `Cancel()`. The rule stands in one place.

### 4.2 The start

```csharp
var builder = WebApplication.CreateBuilder(args);
var shop = builder.Configuration.GetConnectionString("Shop");
builder.Services.AddDbContext<ShopDb>(o => o.UseSqlite(shop));
builder.Services.AddProblemDetails();                            // errors in the standard form
builder.Services.AddValidation();                            // checks [Required], [Range] and so on
builder.Services.AddHttpClient<PriceClient>(c => c.BaseAddress = new("https://prices.example.com"))
    .AddStandardResilienceHandler();                        // time limits, repeats, circuit breaker

var app = builder.Build();
app.UseExceptionHandler(new ExceptionHandlerOptions
{                                                           // or bad input gives 500 in development
    StatusCodeSelector = e => e is BadHttpRequestException bad ? bad.StatusCode : 500,
});
var orders = app.MapGroup("/v1/orders");
```

### 4.3 Reading

```csharp
orders.MapGet("/{id:guid}", async (Guid id, ShopDb db, CancellationToken stop) =>
{
    var order = await db.Orders.AsNoTracking()                  // only for reading, so it's cheaper
        .Where(o => o.Id == id)
        .Select(o => new OrderView(o.Id, o.Status, o.Items.Sum(i => i.Cents * i.Pieces)))
        .SingleOrDefaultAsync(stop);                            // one query, and only what's needed
    return order is null ? Results.NotFound() : Results.Ok(order);
});
```

### 4.4 Creating, safe to repeat

```csharp
orders.MapPost("/", async (NewOrder body, [FromHeader(Name = "Idempotency-Key")] string key,
    ShopDb db, PriceClient prices, CancellationToken stop) =>
{
    IReadOnlyList<Item> items;
    try
    {
        items = await Work.SelectAsync(body.Items, 4, async (i, ct) => new Item
        {
            Product = i.Product, Pieces = i.Pieces,
            Cents = await prices.GetAsync(i.Product, ct),        // never take a price from outside
        }, stop);
    }
    catch (HttpRequestException e) when (e.StatusCode == HttpStatusCode.NotFound)
    {
        return Results.Problem("Unknown product", statusCode: 422);
    }
    var order = new Order { CustomerId = body.CustomerId, Key = key, Items = [.. items] };
    db.Orders.Add(order);
    try { await db.SaveChangesAsync(stop); }                   // order and items in one transaction
    catch (DbUpdateException)                                    // did the unique index say no?
    {
        var first = await db.Orders.AsNoTracking()
            .SingleOrDefaultAsync(o => o.CustomerId == body.CustomerId && o.Key == key, stop);
        if (first is null) throw;
        return Results.Ok(new { first.Id });                    // the same answer as the first time
    }
    return Results.Created($"/v1/orders/{order.Id}", new { order.Id });
});
```

**What they check:** the price comes from our own service and never from the customer. A repeat makes no second order, even if both requests arrive at the same moment, because **the unique index decides** and not a question before it. Not in the code: in real life, the customer comes from the token and not from the body. And the same key with other content should be refused.

### 4.5 Changing, when two do it at once

```csharp
orders.MapPost("/{id:guid}/cancel", async (Guid id, ShopDb db, CancellationToken stop) =>
{
    var order = await db.Orders.FindAsync([id], stop);
    if (order is null) return Results.NotFound();
    if (!order.Cancel()) return Results.Problem("Already on its way", statusCode: 409);
    try { await db.SaveChangesAsync(stop); }
    catch (DbUpdateConcurrencyException) { return Results.Problem("Try again", statusCode: 409); }
    return Results.NoContent();
});
app.Run();
public record NewItem([Required] string Product, [Range(1, 100)] int Pieces);
public record NewOrder([Required] string CustomerId, [MinLength(1)] List<NewItem> Items);
public record OrderView(Guid Id, string Status, long Cents);

public sealed class PriceClient(HttpClient http)
{
    private sealed record Price(long Cents);

    public async Task<long> GetAsync(string product, CancellationToken stop)
    {
        var path = $"/v1/prices/{Uri.EscapeDataString(product)}";
        return (await http.GetFromJsonAsync<Price>(path, stop))!.Cents;
    }
}
```

### 4.6 How long does an object live?

| Lifetime | One for | Use it for |
| --- | --- | --- |
| Singleton | The whole program | Caches, settings, clients. Must be safe for many threads |
| Scoped | Each request | `DbContext`, the current user |
| Transient | Each time you ask | Small helpers without state |

**The classic mistake:** a singleton holds something scoped. Then all requests share one `DbContext`, and it isn't safe for threads. In development, .NET tells you at the start. In a background service, open a scope yourself with `IServiceScopeFactory`.

**The order of the middleware matters:** errors, HTTPS, static files, routing, CORS, sign-in, permissions, limits, and then your code.

## 5. The database with EF Core

| Topic | What to know |
| --- | --- |
| Tracking | EF remembers what it has loaded, and writes only the changes. `AsNoTracking()` for reading |
| N+1 | Lazy loading in a loop: one query for the list, one more for each order. `Include`, or better a `Select` with only what you need |
| `Include` of two lists | Each row of one comes with each row of the other. `AsSplitQuery()` makes two queries |
| Change many rows | `ExecuteUpdateAsync` and `ExecuteDeleteAsync` do it in one step, without loading |
| Your own SQL | `FromSql($"... WHERE CustomerId = {id}")` is safe: the value becomes a parameter. `FromSqlRaw` with a joined text isn't |
| Transaction | One `SaveChanges` is one transaction. For several: `BeginTransactionAsync`. With automatic repeats, wrap it into `CreateExecutionStrategy()` |
| Migrations | Look at the SQL before you release. Run it as a step of the pipeline, and not when 20 servers start at once |
| Slow query | Log the SQL (`LogTo`), copy it, look at its plan. See guide 2 |
| Pool | A `DbContext` lives for one request. For very many requests: `AddDbContextPool` |

EF or Dapper? EF for changes and rules. Dapper or plain SQL for reports and the few very busy queries. Both in one service is fine.

## 6. Work in the background

```csharp
public sealed class MailQueue(Func<string, Task> send, ILogger<MailQueue> log) : BackgroundService
{
    private readonly Channel<string> mails = Channel.CreateBounded<string>(1000);

    public ValueTask AddAsync(string mail, CancellationToken stop) =>
        mails.Writer.WriteAsync(mail, stop);                     // waits when the queue is full

    protected override Task ExecuteAsync(CancellationToken stop) =>
        Task.WhenAll(Enumerable.Range(0, 4).Select(_ => WorkAsync(stop)));

    private async Task WorkAsync(CancellationToken stop)
    {
        await foreach (var mail in mails.Reader.ReadAllAsync(stop))
        {
            try { await send(mail); }
            catch (Exception e) { log.LogError(e, "Mail {Mail} failed", mail); }  // or it ends here
        }
    }
}
```

**The queue is in memory.** After a crash, the mails are gone. If that's not allowed, write them into a table in the same transaction as the order (*outbox*), or use Service Bus.

### 6.1 Azure Functions

| Topic | What to know |
| --- | --- |
| Trigger, binding | What starts it: HTTP, a queue, a timer. And what it reads and writes without your own code |
| Isolated worker | Your code runs in its own process, with any .NET version. The old way, in the same process, ended together with .NET 8 |
| Queue trigger | At least once. So the work must be safe to repeat. After five tries, the message goes to the poison queue |
| Timer | Runs only once, also with many servers. If one run takes too long, the next one waits |
| Durable Functions | Long flows in normal code. The state is saved after each step, and the code runs again from the top. So no random numbers, no clock and no direct calls in the orchestrator |
| Cold start | Flex Consumption with instances that are always ready, or Premium |
| Too many connections | One `HttpClient` and one database client for the whole program, not one per call |

## 7. Tests

`WebApplicationFactory` starts the real program in memory, so you test routing, checks, database and errors together:

```csharp
public class OrderTests
{
    [Fact]
    public async Task ARepeatedRequestMakesOnlyOneOrder()
    {
        using var app = new App();                    // the real program, with a fake price service
        var http = app.CreateClient();
        http.DefaultRequestHeaders.Add("Idempotency-Key", "k1");
        var body = new { customerId = "c1", items = new[] { new { product = "pen", pieces = 2 } } };

        var first = await http.PostAsJsonAsync("/v1/orders", body);
        var again = await http.PostAsJsonAsync("/v1/orders", body);

        Assert.Equal(HttpStatusCode.Created, first.StatusCode);
        Assert.Equal(HttpStatusCode.OK, again.StatusCode);
    }
}
```

- **Use the real kind of database,** in a container (*Testcontainers*). EF's in-memory one knows no unique indexes and no transactions.
- **Unit tests** for rules such as `Cancel`. They need no mocks at all.
- **Time:** give the class a `TimeProvider`, and use `FakeTimeProvider` in the test.

## 8. "What do you do when...?"

| It happens | Do this |
| --- | --- |
| Requests hang, and the CPU does nothing | Too few free threads: look for `.Result` and `.Wait()`. `dotnet-counters monitor` shows the length of the thread pool's queue |
| The memory grows | `dotnet-gcdump collect` twice, then compare. Usual finds: static lists, events nobody unsubscribed, a cache without a limit |
| "Cannot access a disposed context" | Something went on after the request: a missing `await`, or work in the background without its own scope |
| "Task was canceled" | The user left, or a time limit. Look at which token it was. Don't log the first one as an error |
| Calls to another service fail at peak | One `HttpClient` from the factory, time limits, two repeats, a circuit breaker. Then look at the number of open connections |
| JSON is slow or huge | `System.Text.Json` with source generation, smaller answers, streams for large ones |
| It's slow only after a start | JIT and empty caches. ReadyToRun, a warm-up before the traffic, or native AOT for small tools |
| Two servers, and people are signed out | The keys that protect the cookie are different. Store them in one place (*Data Protection*, with Key Vault) |

## 9. Questions they ask

| They ask | Short answer |
| --- | --- |
| `IEnumerable`, `ICollection`, `IList`? | You can walk through it. It has a count and you can add. You can use a position |
| `ref`, `out`, `in`? | Read and write the caller's variable. Must be set by the method. Passed without a copy, only for reading |
| `Span<T>`? | A window into memory, without a copy. It lives only on the stack, so it can't cross an `await`. `Memory<T>` can |
| `abstract` or `interface`? | Shared code and state, one per class. A promise, many per class |
| `Equals` and `GetHashCode`? | Always both, and the hash must not change while the object is a key. Records write both |
| Extension method? | A static method that looks like one of the type. LINQ is made of them |
| `IDisposable` or a finaliser? | Frees at once, with `using`. The finaliser is only the safety net for native things |
| Workstation or server garbage collection? | Small pauses and little memory. Or one heap per core and more speed. Servers use the second one |
| What does nullable (`string?`) do? | Only the compiler checks it. Data from outside can still be null |
| Minimal APIs or controllers? | Less code for small services. Controllers if you need their filters and conventions |
| `IOptions`, `IOptionsSnapshot`, `IOptionsMonitor`? | Read once. New for each request. Tells you about changes, also in singletons |
| How do you write good logs? | `log.LogInformation("Order {Id} paid", id)`: named fields and not a finished text, so you can search for them |

## 10. Practise: 90 minutes

You need the .NET SDK. The code is in `Code\dotnet`.

1. Run `dotnet test` in `Code\dotnet\Shop.Tests`. Then change the unique index in `Data.cs` to a normal one, and see which test fails.
2. Write the loading cache from memory, and explain the `Lazy`.
3. Add an address that lists the orders of a customer, with a cursor.
4. Make the program refuse the same key with other content.
5. Explain in one minute what `await` does. Does it start a new thread?
