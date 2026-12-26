package shop;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

// [input]
public record NewOrder(@NotBlank String customerId, @NotEmpty List<@Valid NewItem> items) {
    public record NewItem(@NotBlank String product, @Min(1) @Max(100) int pieces) {}
}
// [/input]
