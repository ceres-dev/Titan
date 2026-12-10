package dev.cerez.titan.infrastructure.model.out;

import org.jetbrains.annotations.NotNull;

public record ChangePassword(
        @NotNull String oldPassword,
        @NotNull String newPassword
) {
}
