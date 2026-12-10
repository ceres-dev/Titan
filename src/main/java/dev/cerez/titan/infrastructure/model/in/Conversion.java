package dev.cerez.titan.infrastructure.model.in;

import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;

public record Conversion(@NotNull String fromAsset,
                         @NotNull String toAsset,
                         @NotNull BigDecimal amount,
                         boolean fromAmount
) {
}
