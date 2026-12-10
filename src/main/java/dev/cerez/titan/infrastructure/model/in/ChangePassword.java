package dev.cerez.titan.infrastructure.model.in;

import org.jetbrains.annotations.NotNull;
import org.springframework.web.bind.annotation.RequestParam;

public record ChangePassword(@NotNull @RequestParam String oldPassword,
                             @NotNull @RequestParam String newPassword
) {
}
