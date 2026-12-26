package shop;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import jakarta.persistence.EntityManagerFactory;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;
import org.hibernate.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import javax.sql.DataSource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {"spring.jpa.properties.hibernate.generate_statistics=true", "spring.jpa.properties.hibernate.session_factory.statement_inspector=shop.ShopTests$Spy", "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=off"})
@Import({Traps.class, Traps.Other.class})
class ShopTests {
    static final List<String> SQL = new CopyOnWriteArrayList<>();
    public static class Spy implements org.hibernate.resource.jdbc.spi.StatementInspector { public String inspect(String s) { SQL.add(s); return s; } }
    @LocalServerPort int port;
    @Autowired Orders orders; @Autowired Checkout checkout; @Autowired Traps traps; @Autowired Mailer mailer; @Autowired EntityManagerFactory factory; @Autowired PlatformTransactionManager tx; @Autowired DataSource data;
    @MockitoBean Prices prices;
    final HttpClient http = HttpClient.newHttpClient();

    @BeforeEach void start() { orders.deleteAll(); mailer.sent.clear(); when(prices.of("pen")).thenReturn(200L); when(prices.of("mug")).thenReturn(1500L); when(prices.of("ghost")).thenThrow(new UnknownProduct("ghost")); }

    HttpRequest post(String path, String body, String key) { var r = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/v1/orders" + path)).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body)); if (key != null) r.header("Idempotency-Key", key); return r.build(); }
    HttpResponse<String> send(HttpRequest r) throws Exception { return http.send(r, HttpResponse.BodyHandlers.ofString()); }
    static String body(String product, int pieces) { return "{\"customerId\":\"c1\",\"items\":[{\"product\":\"%s\",\"pieces\":%d},{\"product\":\"mug\",\"pieces\":1}]}".formatted(product, pieces); }
    static UUID id(HttpResponse<String> r) { return UUID.fromString(r.body().replaceAll(".*\"id\":\"([^\"]+)\".*", "$1")); }
    long statements(Runnable r) { var s = factory.unwrap(SessionFactory.class).getStatistics(); s.clear(); r.run(); return s.getPrepareStatementCount(); }

    @Test void createsOnceAndReads() throws Exception {
        var a = send(post("", body("pen", 2), "k1")); assertThat(a.statusCode()).isEqualTo(201); assertThat(a.headers().firstValue("Location")).contains("/v1/orders/" + id(a));
        var b = send(post("", body("pen", 2), "k1")); assertThat(b.statusCode()).isEqualTo(200); assertThat(id(b)).isEqualTo(id(a)); assertThat(id(a).version()).isEqualTo(7);
        var view = send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/v1/orders/" + id(a))).build()); assertThat(view.body()).contains("\"cents\":1900").contains("\"status\":\"NEW\"");
        assertThat(statements(() -> orders.view(id(a)))).isEqualTo(1);
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var all = pool.invokeAll(Collections.nCopies(12, (Callable<Integer>) () -> send(post("", body("pen", 2), "race")).statusCode())).stream().map(f -> { try { return f.get(); } catch (Exception e) { throw new RuntimeException(e); } }).collect(Collectors.groupingBy(x -> x, Collectors.counting()));
            assertThat(all).isEqualTo(Map.of(201, 1L, 200, 11L));
        }
        assertThat(orders.count()).isEqualTo(2);
    }
    @Test void refusesBadInput() throws Exception {
        var bad = send(post("", body("pen", 0), "k")); assertThat(bad.statusCode()).isEqualTo(400); assertThat(bad.headers().firstValue("Content-Type")).contains("application/problem+json"); verify(prices, never()).of(any());
        assertThat(send(post("", "{\"customerId\":\"c1\",\"items\":[]}", "k")).statusCode()).isEqualTo(400); assertThat(send(post("", body("pen", 1), null)).statusCode()).isEqualTo(400); assertThat(send(post("", "{", "k")).statusCode()).isEqualTo(400);
        assertThat(send(post("", body("ghost", 1), "k")).statusCode()).isEqualTo(422); assertThat(send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/v1/orders/" + UUID.randomUUID())).build()).statusCode()).isEqualTo(404);
    }
    @Test void cancels() throws Exception {
        var id = id(send(post("", body("pen", 1), "k"))); assertThat(send(post("/" + id + "/cancel", "", null)).statusCode()).isEqualTo(204); assertThat(orders.findById(id).orElseThrow().getStatus()).isEqualTo(Order.Status.CANCELLED); assertThat(mailer.sent).containsExactly(id);
        assertThat(send(post("/" + UUID.randomUUID() + "/cancel", "", null)).statusCode()).isEqualTo(404);
        try (var c = data.getConnection(); var s = c.createStatement()) { s.executeUpdate("UPDATE orders SET status = 'SENT'"); if (!c.getAutoCommit()) c.commit(); }
        var late = send(post("/" + id + "/cancel", "", null)); assertThat(late.statusCode()).isEqualTo(409); assertThat(late.body()).contains("Already on its way");
    }
    @Test void twoAtOnce() {
        var id = orders.saveAndFlush(new Order("c", "k", List.of(new Item("pen", 1, 1)))).getId(); var one = orders.findById(id).orElseThrow(); var two = orders.findById(id).orElseThrow();
        one.cancel(); orders.saveAndFlush(one); two.cancel(); assertThatThrownBy(() -> orders.saveAndFlush(two)).isInstanceOf(OptimisticLockingFailureException.class);
    }
    @Test void transactions() {
        assertThat(traps.inside()).isTrue(); assertThat(traps.calledFromTheSameClass()).as("called from the same class").isFalse();
        var id = orders.saveAndFlush(new Order("c", "k", List.of())).getId();
        assertThatThrownBy(() -> traps.changeThenUnchecked(id)).isInstanceOf(IllegalStateException.class); assertThat(orders.findById(id).orElseThrow().getStatus()).isEqualTo(Order.Status.NEW);
        assertThatThrownBy(() -> traps.changeThenCheckedWithRule(id)).isInstanceOf(Exception.class); assertThat(orders.findById(id).orElseThrow().getStatus()).isEqualTo(Order.Status.NEW);
        assertThatThrownBy(() -> traps.changeThenChecked(id)).isInstanceOf(Exception.class); assertThat(orders.findById(id).orElseThrow().getStatus()).as("a checked exception commits").isEqualTo(Order.Status.CANCELLED);
        assertThatThrownBy(traps::catchesTooLate).isInstanceOf(org.springframework.transaction.UnexpectedRollbackException.class); assertThat(traps.asyncHasItsOwn()).isFalse();
        var ro = orders.saveAndFlush(new Order("c", "k3", List.of())).getId(); traps.changeWhileReadOnly(ro); assertThat(orders.findById(ro).orElseThrow().getStatus()).as("read only: not saved").isEqualTo(Order.Status.NEW);
        var t = new TransactionTemplate(tx); var other = orders.saveAndFlush(new Order("c", "k2", List.of())).getId();
        t.executeWithoutResult(s -> { checkout.cancel(other); assertThat(mailer.sent).isEmpty(); s.setRollbackOnly(); }); assertThat(mailer.sent).as("no mail after a rollback").isEmpty();
    }
    @Test void loading() {
        for (int i = 0; i < 5; i++) orders.saveAndFlush(new Order("c", "k" + i, List.of(new Item("pen", 1, 1), new Item("mug", 1, 1))));
        assertThat(statements(() -> assertThat(traps.touchEachOrder("c")).isEqualTo(10))).as("N+1").isEqualTo(6); assertThat(statements(() -> assertThat(orders.withItems("c")).hasSize(5).allSatisfy(o -> assertThat(o.getItems()).hasSize(2)))).isEqualTo(1);
        var em = factory.createEntityManager(); var page = em.createQuery("select o from Order o join fetch o.items order by o.id", Order.class).setMaxResults(2); SQL.clear(); assertThat(page.getResultList()).hasSize(2); assertThat(SQL).hasSize(1); assertThat(SQL.getFirst()).as("the limit is in a subquery, and not in memory").contains("fetch first").contains("(select");
        SQL.clear(); em.createQuery("select o from Order o order by o.id", Order.class).setMaxResults(2).getResultList(); assertThat(SQL.getFirst()).contains("fetch first"); em.close();
        var lazy = orders.findAll().getFirst(); assertThatThrownBy(lazy::getItems).isInstanceOf(LazyInitializationException.class);
    }
}
