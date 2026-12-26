package shop;

import static org.assertj.core.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {"spring.http.clients.read-timeout=400ms", "spring.datasource.hikari.maximum-pool-size=1", "spring.datasource.hikari.connection-timeout=400", "spring.datasource.url=jdbc:h2:mem:other;DB_CLOSE_DELAY=-1"})
@org.springframework.context.annotation.Import({Traps.class, Traps.Other.class})
class PricesTests {
    static HttpServer server; static AtomicInteger calls = new AtomicInteger();
    @Autowired Prices prices; @Autowired Traps traps;
    @DynamicPropertySource static void url(DynamicPropertyRegistry r) throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0); server.setExecutor(java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/v1/prices/", x -> { int n = calls.incrementAndGet(); var p = x.getRequestURI().getPath(); var body = "{\"cents\": 200}".getBytes();
            try { if (p.endsWith("/slow")) Thread.sleep(1200); } catch (InterruptedException e) { }
            int code = p.endsWith("/ghost") ? 404 : p.endsWith("/broken") || p.endsWith("/twice") && n < 3 ? 503 : 200; x.getResponseHeaders().add("Content-Type", "application/json"); try { x.sendResponseHeaders(code, body.length); x.getResponseBody().write(body); } catch (java.io.IOException e) { } x.close(); });
        server.start(); r.add("prices.url", () -> "http://127.0.0.1:" + server.getAddress().getPort());
    }
    @AfterAll static void stop() { server.stop(0); }
    @BeforeEach void zero() { calls.set(0); }
    @Test void repeats() {
        assertThat(prices.of("pen")).isEqualTo(200); assertThat(calls).hasValue(1); calls.set(0); assertThat(prices.of("twice")).isEqualTo(200); assertThat(calls).as("two failures, then fine").hasValue(3);
        calls.set(0); assertThatThrownBy(() -> prices.of("broken")).isInstanceOf(org.springframework.web.client.HttpServerErrorException.class); assertThat(calls).hasValue(3);
        calls.set(0); assertThatThrownBy(() -> prices.of("ghost")).isInstanceOf(UnknownProduct.class); assertThat(calls).as("a 404 isn't repeated").hasValue(1);
        calls.set(0); long at = System.nanoTime(); assertThatThrownBy(() -> prices.of("slow")).isInstanceOf(org.springframework.web.client.RestClientException.class); assertThat(calls).hasValue(3); assertThat((System.nanoTime() - at) / 1_000_000).isLessThan(2600);
    }
    @Test void requiresNewNeedsASecondConnection() { assertThatThrownBy(() -> traps.outer()).hasMessageContaining("Could not open"); }
}
