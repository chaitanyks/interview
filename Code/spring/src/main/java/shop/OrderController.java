package shop;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.*;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// [controller]
@RestController
@RequestMapping("/v1/orders")
class OrderController {
    private final Orders orders;
    private final Checkout checkout;

    OrderController(Orders orders, Checkout checkout) {
        this.orders = orders;
        this.checkout = checkout;
    }

    @GetMapping("/{id}")
    OrderView get(@PathVariable UUID id) {
        return orders.view(id).orElseThrow(NotFound::new);
    }

    @PostMapping
    ResponseEntity<Map<String, UUID>> place(@RequestHeader("Idempotency-Key") String key,
                                            @Valid @RequestBody NewOrder body) {
        var placed = checkout.place(body, key);
        var answer = Map.of("id", placed.id());
        if (!placed.isNew()) return ResponseEntity.ok(answer);         // the same as the first time
        return ResponseEntity.created(URI.create("/v1/orders/" + placed.id())).body(answer);
    }

    @PostMapping("/{id}/cancel")
    ResponseEntity<?> cancel(@PathVariable UUID id) {
        if (checkout.cancel(id)) return ResponseEntity.noContent().build();
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Already on its way");
        return ResponseEntity.of(problem).build();
    }
}
// [/controller]

// [errors]
@RestControllerAdvice
class Errors extends ResponseEntityExceptionHandler {   // Spring's own errors get the same form
    @ExceptionHandler
    ProblemDetail on(NotFound e) { return ProblemDetail.forStatus(404); }

    @ExceptionHandler
    ProblemDetail on(UnknownProduct e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(422), "Unknown product");
    }

    @ExceptionHandler
    ProblemDetail on(OptimisticLockingFailureException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Somebody was faster");
    }
}
// [/errors]
