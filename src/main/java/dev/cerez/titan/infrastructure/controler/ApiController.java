package dev.cerez.titan.infrastructure.controler;

import dev.cerez.titan.TitanApplication;
import dev.cerez.titan.command.exception.CommandException;
import dev.cerez.titan.command.exception.CommandUserException;
import dev.cerez.titan.connector.connectors.BinanceConnector;
import dev.cerez.titan.connector.exception.ApiException;
import dev.cerez.titan.core.managers.EnvironmentManager;
import dev.cerez.titan.infrastructure.model.*;
import dev.cerez.titan.infrastructure.user.custom.TitanUserDetails;
import dev.cerez.titan.log.Log;
import dev.cerez.titan.utils.TemporalRefence;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    public final TitanApplication titan;

    public TemporalRefence<Balance> balance = new TemporalRefence<>(TimeUnit.SECONDS, 30);

    @GetMapping("/balance")
    public ResponseEntity<Balance> getBalance(@AuthenticationPrincipal TitanUserDetails user) {
        return ResponseEntity.ok(getPort(user).getBalance());
    }

    @GetMapping("/time")
    public ResponseEntity<Time> getTime(@AuthenticationPrincipal TitanUserDetails user) {
        return ResponseEntity.ok(getPort(user).getTime());
    }

    @GetMapping("/strategy")
    public ResponseEntity<List<Strategy>> getStrategy(@AuthenticationPrincipal TitanUserDetails user) {
        return ResponseEntity.ok(getPort(user).getStrategy());
    }

    @GetMapping("/logs")
    public ResponseEntity<List<LogRecord>> getLogs(@AuthenticationPrincipal TitanUserDetails user) {
        return ResponseEntity.ok(getPort(user).getLogs());
    }

    @GetMapping("/info")
    public ResponseEntity<Void> getInfo(@AuthenticationPrincipal TitanUserDetails user) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @GetMapping("/positions")
    public ResponseEntity<List<Position>> getPositions(@AuthenticationPrincipal TitanUserDetails user) {
        return ResponseEntity.ok(getPort(user).getPositions());
    }

    @GetMapping("/telemetry")
    private ResponseEntity<Telemetry> getTelemetry(@AuthenticationPrincipal TitanUserDetails user) {
        return ResponseEntity.ok(getPort(user).getTelemetry());
    }

    @PostMapping("/command")
    public ResponseEntity<Void> executeCommand(@AuthenticationPrincipal TitanUserDetails user,
                                               @NotNull @RequestParam String command
    ) {
        try {
            getPort(user).executeCommand(command);
            Log.info("User:%s execute=%s", user.getUsername(), command);
        } catch (CommandException e){
            if (e instanceof CommandUserException eu) {
                Log.warning("exception=%s exec=\"%s\" resason=%s", e.getClass().getSimpleName(), command, eu.getReason());
            }else {
                Log.warning("exception=%s exec=\"%s\"", e.getClass().getSimpleName(), command);
            }
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(@AuthenticationPrincipal TitanUserDetails user,
                                          @NotNull @RequestBody String asset,
                                          @NotNull @RequestBody BigDecimal amount,
                                          @NotNull @RequestBody String direction
    ){
        try {
            BinanceConnector.Transfer.valueOf(direction.toUpperCase());
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
        try {
            getPort(user).transferBalance(asset, amount, BinanceConnector.Transfer.valueOf(direction.toUpperCase()));
        }catch (ApiException e){
            Log.exception(e);
            return ResponseEntity.badRequest().build();
        }catch (Exception e){
            Log.exception(e);
            return ResponseEntity.internalServerError().build();
        }
        Log.info("User:%s Transfer %s @ %.4f %s", user.getUsername(), asset, amount, direction.toUpperCase());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/conversion")
    public ResponseEntity<Void> conversion(@AuthenticationPrincipal TitanUserDetails user,
                                           @NotNull @RequestBody String fromAsset,
                                           @NotNull @RequestBody String toAsset,
                                           @NotNull @RequestBody BigDecimal amount,
                                           @RequestBody boolean fromAmount
    ){
        try {
            getPort(user).conversion(fromAsset, toAsset, amount, fromAmount);
        }catch (ApiException e){
            Log.exception(e);
            return ResponseEntity.badRequest().build();
        }catch (Exception e){
            Log.exception(e);
            return ResponseEntity.internalServerError().build();
        }
        Log.info("User:%s Conversion %s -> %s @ %.4f", user.getUsername(), fromAsset, toAsset, amount);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/subscribe")
    public ResponseEntity<Void> subscribe(@AuthenticationPrincipal TitanUserDetails user,
                                          @NotNull @RequestParam String subscribe
    ){
        try {
            EnvironmentManager.EnvironmentPort.Subscribe.valueOf(subscribe);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
        getPort(user).subscribe(EnvironmentManager.EnvironmentPort.Subscribe.valueOf(subscribe));
        return  ResponseEntity.ok().build();
    }

    @DeleteMapping("/subscribe")
    public ResponseEntity<Void> unsubscribe(@AuthenticationPrincipal TitanUserDetails user,
                                          @NotNull @RequestBody String subscribe
    ){
        try {
            EnvironmentManager.EnvironmentPort.Subscribe.valueOf(subscribe);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
        getPort(user).unsubscribe(EnvironmentManager.EnvironmentPort.Subscribe.valueOf(subscribe));
        return  ResponseEntity.ok().build();
    }


    private @NotNull EnvironmentManager.EnvironmentPort getPort(@NotNull TitanUserDetails user) {
        return titan.getEnvironmentManager(user.getId()).getPort();
    }
}
