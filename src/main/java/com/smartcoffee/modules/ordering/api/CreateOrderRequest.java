package com.smartcoffee.modules.ordering.api;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record CreateOrderRequest(@NotNull UUID cartId, @NotBlank String fulfillmentType,
        @Size(max = 500) String specialInstructions) {
}
