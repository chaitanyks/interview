using Microsoft.EntityFrameworkCore;

namespace Shop;

// [model]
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
// [/model]
