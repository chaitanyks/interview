using System.Collections.Concurrent;
using System.Threading.Channels;

namespace Shop;

// [money]
public readonly record struct Money(long Cents, string Currency)
{
    public static Money operator +(Money a, Money b) => a.Currency == b.Currency
        ? a with { Cents = checked(a.Cents + b.Cents) }
        : throw new InvalidOperationException($"{a.Currency} and {b.Currency} don't add up");
}
// [/money]

// [patterns]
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
// [/patterns]

public static class Work
{
    // [limit]
    public static async Task<IReadOnlyList<TOut>> SelectAsync<TIn, TOut>(IReadOnlyList<TIn> items,
        int atOnce, Func<TIn, CancellationToken, Task<TOut>> work, CancellationToken stop)
    {
        var results = new TOut[items.Count];                     // the same order as the items
        var how = new ParallelOptions { MaxDegreeOfParallelism = atOnce, CancellationToken = stop };
        await Parallel.ForAsync(0, items.Count, how,             // the first error stops the rest
            async (i, ct) => results[i] = await work(items[i], ct));
        return results;
    }
    // [/limit]
}

// [cache]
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
// [/cache]

// [channel]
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
// [/channel]
