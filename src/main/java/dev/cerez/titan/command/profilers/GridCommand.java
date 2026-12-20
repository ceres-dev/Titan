package dev.cerez.titan.command.profilers;

import dev.cerez.titan.command.Arguments;
import dev.cerez.titan.command.BaseCommand;
import dev.cerez.titan.command.ProfilerSetup;
import dev.cerez.titan.connector.ExchangeConnector;
import dev.cerez.titan.connector.connectors.BinanceConnector;
import dev.cerez.titan.core.event.EventHandler;
import dev.cerez.titan.core.event.Listener;
import dev.cerez.titan.core.event.events.manager.funding.time.*;
import dev.cerez.titan.core.managers.BalanceMaxRiskManager;
import dev.cerez.titan.core.managers.EnvironmentManager;
import dev.cerez.titan.core.strategy.financing.timely.TimelyFinancingManager;
import dev.cerez.titan.core.strategy.grid.GridManager;
import dev.cerez.titan.core.strategy.grid.model.SideGrid;
import dev.cerez.titan.discord.DiscordConnector;
import dev.cerez.titan.infrastructure.model.in.Command;
import dev.cerez.titan.storage.StorageManager;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;

@ToString
public class GridCommand extends BaseCommand implements ProfilerSetup {
    public GridCommand(EnvironmentManager environmentManager) {
        super("grid", "g", environmentManager);
    }

    @Override
    public void execute(@NotNull Arguments args) {
        StorageManager storageManager = environmentManager.getStorageManager();
        ExchangeConnector connector = environmentManager.getConnector();
        DiscordConnector discordConnector = environmentManager.getDiscordConnector();

        GridManager.GridManagerConfig gridConfigDefault = GridManager.GridManagerConfig.builder()
                .baseAsset("SPY")
                .quoteAsset("USDT")
                .stepSizeHighActivity(new BigDecimal("1"))
                .stepSizeMediumActivity(new BigDecimal("0.6"))
                .stepSizeLowActivity(new BigDecimal("0.4"))
                .sizePerOrderBaseAsset(new BigDecimal("0.01"))
                .minOrderGreed(15)
                .minOrderSafe(20)
                .leverage(5)
                .sideGrid(SideGrid.LONG)
                .build();

        TimelyFinancingManager.FundingManagerConfig fundingConfigDefault = TimelyFinancingManager.FundingManagerConfig.builder()
                .sendTrade(true)
                .useNative(true)
                .fundingRateMax(new BigDecimal("1"))
                .leverage(5)
                .nativeCpu(1)
                .offsetOpenPositon(500)
                .offsetClosePositon(850)
                .fundingRateMin(BigDecimal.valueOf(0.0018))
                .maxLimitSymbolsCandidate(2)
                .build();

        BalanceMaxRiskManager.BalanceMaxRiskManagerConfig balanceMaxRiskManagerConfigDefault = BalanceMaxRiskManager.BalanceMaxRiskManagerConfig.builder()
                .balanceDivision(Map.of("SPY", BigDecimal.ONE))
                .build();

        BalanceMaxRiskManager balanceMaxRiskManager = new BalanceMaxRiskManager(storageManager.saveConfig(balanceMaxRiskManagerConfigDefault), connector);
        GridManager gridManager = new GridManager(storageManager.saveConfig(gridConfigDefault), connector);
        gridManager.setBalanceMaxRiskManager(balanceMaxRiskManager);
        gridManager.setName("SPY");
//        gridManager.start();

        TimelyFinancingManager fundingOnTimeManager = new TimelyFinancingManager(storageManager.saveConfig(fundingConfigDefault), (BinanceConnector) connector);
        fundingOnTimeManager.setName("Funding");
        fundingOnTimeManager.start();

        discordConnector.setStatusProfiler(gridManager);

        //noinspection unused
        environmentManager.getEventManager().registerListener(new Listener() {

            private final EnvironmentManager.EnvironmentPort port = environmentManager.getPort();

            @EventHandler
            public void onClosePosition(ClosePositionEvent event) {
//                port.executeCommand("start %s;".formatted(gridManager.getId()));
            }
            @EventHandler
            public void onOpenPosition(OpenPositionEvent event) {
                port.executeCommand(new Command("ed \"Posición abierta ya sabes owo\";"));
            }
            @EventHandler
            public void onCollectBalance(CollectBalanceEvent event) {
//                port.executeCommand("stop %s;".formatted(gridManager.getId()));
            }
            @EventHandler
            public void onAbort(AbortEvent event) {
//                port.executeCommand("start %s;".formatted(gridManager.getId()));
            }
            @EventHandler
            public void onExitWindow(ExitWindowEvent event) {
//                port.executeCommand("start %s;".formatted(gridManager.getId()));
            }
        });
    }

    public record FundingTelemetry(String symbol,
                                   BigDecimal fundingRate,
                                   BigInteger quoteAmount2Layer,
                                   BigInteger quoteAmount4Layer,
                                   BigInteger quoteAmount6Layer,
                                   BigDecimal quoteVolumen1Hour,
                                   BigDecimal quoteVolumen1Minute,
                                   BigDecimal diffPercentCandle, // Diferencia % en el segundo exacto
                                   long interval,
                                   long date
    ) {}
}
