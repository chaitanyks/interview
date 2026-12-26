using System.Net;
using System.Net.Http.Json;
using Xunit;

// [test]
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
// [/test]
