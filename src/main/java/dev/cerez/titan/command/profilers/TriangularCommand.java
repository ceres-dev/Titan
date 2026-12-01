package dev.cerez.titan.command.profilers;

import dev.cerez.titan.command.Arguments;
import dev.cerez.titan.command.BaseCommand;
import dev.cerez.titan.command.ProfilerSetup;
import dev.cerez.titan.connector.ExchangeConnector;
import dev.cerez.titan.connector.connectors.BinanceConnector;
import dev.cerez.titan.core.managers.EnvironmentManager;
import dev.cerez.titan.core.strategy.triangular.TriangularManager;
import dev.cerez.titan.core.strategy.triangular.engine.engines.SearchTriangularEngineJava;
import dev.cerez.titan.core.strategy.triangular.utils.Loader;
import dev.cerez.titan.log.Log;
import dev.cerez.titan.storage.StorageManager;
import dev.cerez.titan.storage.storages.StorageManagerJsonLocal;
import dev.cerez.titan.storage.storages.StorageManagerMemory;
import dev.cerez.titan.utils.Utils;
import dev.cerez.titan.utils.telemtry.TelemetryCollector;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class TriangularCommand extends BaseCommand implements ProfilerSetup {
    public TriangularCommand(EnvironmentManager environmentManager) {
        super("triangular", "t", environmentManager);
    }

    @Override
    public void execute(@NotNull Arguments args) {
        Log.info("Starting...");

        TelemetryCollector.TelemetryConfig telemetryConfig = TelemetryCollector.TelemetryConfig.builder()
                .maxDelaysDeltaComputeNanoTime(500)
                .stepsAddDelayComputeNanoTime(10)
                .build();
        TriangularManager.TriangularManagerConfiguration triangularManagerConfig = TriangularManager.TriangularManagerConfiguration.builder()
                .maxSymbolsHighVolumen(900)
                .maxSymbolsLowVolumen(90)
                .banAssets(Set.of("TRY"))
                .maxCycleLength(4)
                .minCycleLength(3)
                .engine(SearchTriangularEngineJava.class)
                .build();

        TelemetryCollector telemetry =  new TelemetryCollector(telemetryConfig);
        Loader loader =                 new Loader();
        StorageManager storageManager = new StorageManagerMemory(Utils.getRootId());
        StorageManagerJsonLocal storageManagerJsonLocal = new StorageManagerJsonLocal(Utils.getRootId());
        ExchangeConnector exchangeConnector =           new BinanceConnector(storageManagerJsonLocal.createSubProfiler("testnetSpot"));

        exchangeConnector.setTelemetry(telemetry);
        exchangeConnector.start();
        storageManager.saveIfNotExits(triangularManagerConfig);
        TriangularManager manager = new TriangularManager(storageManager, exchangeConnector);
        manager.setTelemetry(telemetry);
        manager.start();
        loader.printLoader(telemetry);
    }
}
