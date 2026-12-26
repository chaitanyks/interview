package shop;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;

// [prices]
@Component
class Prices {
    record Price(long cents) {}
    private final RestClient http;

    Prices(RestClient.Builder builder, @Value("${prices.url}") String url) {
        http = builder.baseUrl(url).build();
    }

    @Retryable(includes = RestClientException.class, excludes = HttpClientErrorException.class,
               maxRetries = 2, delay = 100, multiplier = 2, jitter = 50)
    public long of(String product) {
        try {
            return http.get().uri("/v1/prices/{product}", product)
                .retrieve().body(Price.class).cents();
        } catch (HttpClientErrorException.NotFound e) {
            throw new UnknownProduct(product);
        }
    }
}
// [/prices]
