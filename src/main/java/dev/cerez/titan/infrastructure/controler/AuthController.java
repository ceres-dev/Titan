package dev.cerez.titan.infrastructure.controler;


import dev.cerez.titan.infrastructure.model.out.Account;
import dev.cerez.titan.infrastructure.model.out.ChangePassword;
import dev.cerez.titan.infrastructure.user.custom.TitanUserDetails;
import dev.cerez.titan.infrastructure.user.custom.TitanUserDetailsService;
import dev.cerez.titan.log.Log;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    public static final int MAX_PASSWORD_LENGTH = 32;
    public static final int MIN_PASSWORD_LENGTH = 8;

    private final TitanUserDetailsService userDetailsService;

    @PostMapping("/changePassword")
    public ResponseEntity<Void> changePassword(
            @NotNull @AuthenticationPrincipal TitanUserDetails user,
            @NotNull @RequestBody ChangePassword changePassword) {
        String newPassword = changePassword.newPassword();
        String oldPassword = changePassword.oldPassword();
        if (oldPassword.equals(newPassword)) {
            return ResponseEntity.badRequest().build();
        }
        if (!checkPassword(newPassword)) {
            return ResponseEntity.badRequest().build();
        }
        try {
            userDetailsService.changePassword(
                    user.getId(),
                    oldPassword,
                    newPassword
            );
        } catch (BadCredentialsException | UsernameNotFoundException e) {
            return ResponseEntity.badRequest().build();
        }


        Log.info("Password changed for user %s", user.getId());
        return ResponseEntity.noContent().build();
    }

    private boolean checkPassword(@NotNull String pwd) {
        return pwd.length() > MIN_PASSWORD_LENGTH && pwd.length() < MAX_PASSWORD_LENGTH;
    }

    @GetMapping("/account")
    public ResponseEntity<Account> getUsername(@NotNull @AuthenticationPrincipal TitanUserDetails user) {
        return ResponseEntity.ok(new Account(user.getUsername()));
    }

}
