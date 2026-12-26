using System.ComponentModel.DataAnnotations;
using System.Net;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Shop;

// [start]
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
// [/start]

// [get]
orders.MapGet("/{id:guid}", async (Guid id, ShopDb db, CancellationToken stop) =>
{
    var order = await db.Orders.AsNoTracking()                  // only for reading, so it's cheaper
        .Where(o => o.Id == id)
        .Select(o => new OrderView(o.Id, o.Status, o.Items.Sum(i => i.Cents * i.Pieces)))
        .SingleOrDefaultAsync(stop);                            // one query, and only what's needed
    return order is null ? Results.NotFound() : Results.Ok(order);
});
// [/get]

// [post]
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
// [/post]

// [cancel]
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
// [/cancel]

// [types]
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
// [/types]
