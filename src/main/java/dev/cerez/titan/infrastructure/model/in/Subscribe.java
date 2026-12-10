package dev.cerez.titan.infrastructure.model.in;

import dev.cerez.titan.core.managers.EnvironmentManager;
import org.jetbrains.annotations.NotNull;

public record Subscribe(@NotNull EnvironmentManager.EnvironmentPort.Subscribes subscribe) {
}
