package dev.cerez.titan.infrastructure.model.in;

import dev.cerez.titan.connector.ExchangeConnector;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;

public record Transfer(@NotNull String asset,
                       @NotNull BigDecimal amount,
                       @NotNull ExchangeConnector.Transfer direction
) {
}
