using System.Diagnostics;
static class Snippets
{
    public static int Lazy(Action<int> print)
    {
        var numbers = new List<int> { 1, 2, 3 };
        var big = numbers.Where(n => n > 1);   // not run yet
        numbers.Add(4);
        print(big.Count());                    // 3: it runs now
        return big.Count();
    }
    record Page(string User, int Orders);
    static async Task<string> GetUserAsync(int id, CancellationToken t) { await Task.Delay(200, t); return "u" + id; }
    static async Task<int> GetOrdersAsync(int id, CancellationToken t) { await Task.Delay(200, t); return id * 2; }
    static async Task<Page> Load(int id, CancellationToken token)
    {
        // Start both, then wait for both.
        var user = GetUserAsync(id, token);
        var orders = GetOrdersAsync(id, token);
        await Task.WhenAll(user, orders);
        return new Page(await user, await orders);
    }
    static int now, most, sent;
    static async Task SendAsync(int id, CancellationToken t) { int n = Interlocked.Increment(ref now); lock (typeof(Snippets)) most = Math.Max(most, n); await Task.Delay(10, t); Interlocked.Decrement(ref now); Interlocked.Increment(ref sent); }
    static async Task Limited(int[] ids, CancellationToken token)
    {
        // At most 10 calls at a time.
        var options = new ParallelOptions {
            MaxDegreeOfParallelism = 10,
            CancellationToken = token
        };
        await Parallel.ForEachAsync(ids, options,
            async (id, stop) => await SendAsync(id, stop));
    }
    static void Check(bool ok, string what) { if (!ok) throw new Exception("FAILED " + what); }
    static async Task Main()
    {
        int seen = 0; Lazy(n => seen = n); Check(seen == 3, "linq");
        var w = Stopwatch.StartNew(); var p = await Load(4, default); Check(p == new Page("u4", 8) && w.ElapsedMilliseconds < 380, "parallel " + w.ElapsedMilliseconds);
        await Limited(Enumerable.Range(0, 100).ToArray(), default); Check(sent == 100 && most <= 10 && most > 3, "limit " + most);
        // facts used in the text
        var s1 = new P { X = 1 }; var s2 = s1; s2.X = 5; Check(s1.X == 1, "structs are copied");
        object boxed = 3; Check(boxed is int, "boxing");
        Check("ab" + "c" == "abc" && new R(1) == new R(1) && !ReferenceEquals(new R(1), new R(1)), "records compare values");
        async Task Boom() { await Task.Yield(); throw new InvalidOperationException("x"); }
        try { await Task.WhenAll(Boom(), Boom()); } catch (InvalidOperationException) { sent = -1; } Check(sent == -1, "await throws the first one");
        var all = Task.WhenAll(Boom(), Boom()); try { await all; } catch { } Check(all.Exception!.InnerExceptions.Count == 2, "task keeps both");
        Console.WriteLine("new C# code: all tests passed");
    }
    struct P { public int X; }
    record R(int A);
}
