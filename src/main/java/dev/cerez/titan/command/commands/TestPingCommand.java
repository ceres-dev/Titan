package dev.cerez.titan.command.commands;

import dev.cerez.titan.command.Arguments;
import dev.cerez.titan.command.BaseCommand;
import dev.cerez.titan.command.exception.CommandUserException;
import dev.cerez.titan.core.managers.EnvironmentManager;
import dev.cerez.titan.log.Log;
import dev.cerez.titan.utils.Provider;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

public class TestPingCommand extends BaseCommand {
    public TestPingCommand(EnvironmentManager environmentManager) {
        super("testPing", "tpg", environmentManager);
    }

    @Override
    protected void execute(@NotNull Arguments args) throws CommandUserException {
        args.minLength(1);
        Provider<Double> providerPing = switch (args.get(0)){
            case "ws" -> () -> getEnvironmentManager().getConnector().wsPing();
            case "f" -> () -> getEnvironmentManager().getConnector().fPing();
            case "s" -> () -> getEnvironmentManager().getConnector().sPing();
            default -> throw new IllegalStateException("Unexpected value: " + args.get(0));
        };
        int k;
        if (args.length() >= 2){
            k = args.getInteger(1);
        }else {
            k = 10;
        }
        ArrayList<Double> list = new ArrayList<>(k);
        for (int i = 0; i < k; i++){
            double ping = providerPing.get();
            list.add(ping);
            Log.info("[%d] Ping %.3f", i+1, ping);
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(500));
        }
        Log.info("min=%.3f max=%.3f avg=%.3f",
                list.stream().mapToDouble(Double::doubleValue).min().orElse(-1D),
                list.stream().mapToDouble(Double::doubleValue).max().orElse(-1D),
                list.stream().mapToDouble(Double::doubleValue).average().orElse(-1D)
        );
    }
}
