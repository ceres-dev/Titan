package dev.cerez.titan.utils.telemtry;

import dev.cerez.titan.connector.BaseExchangeConnector;
import dev.cerez.titan.core.strategy.triangular.engine.SearchTriangularEngine;
import dev.cerez.titan.utils.Configurable;
import dev.cerez.titan.utils.Utils;
import lombok.*;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

@Data
@Getter(AccessLevel.NONE)
@Setter(AccessLevel.NONE)
public class TelemetryCollector implements TelemetryConnector, Configurable<TelemetryCollector.TelemetryConfig> {

    @Getter
    private final TelemetryConfig config;
    private final Executor executor = Executors.newSingleThreadExecutor(Utils.getThreadFactory(this));

    @NotNull
    private LinkedList<Long> deltaDelayComputeNanoTimeList = new LinkedList<>();
    private LinkedList<SearchTriangularEngine.Opportunity> opportunities = new LinkedList<>();
    private LinkedList<TelemetryRequestConnector> requestConnectors = new LinkedList<>();
    private long totalUpdateCounter = 0;
    private int updateCounterPrev = 0;
    private int updateCounterCurrentInFrameTime = 0;

    public TelemetryCollector(TelemetryConfig telemetryConfig) {
        this.config = telemetryConfig;
        executor.execute(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(config.timeFrameCounterUpdate));
                updateCounterPrev = updateCounterCurrentInFrameTime;
                updateCounterCurrentInFrameTime = 0;
            }
        });
    }

    public volatile boolean inSnapshot = false;

    public TelemetrySnapshot getSnapshot() {
        inSnapshot = true;
        var snapshot = new TelemetrySnapshot(
                getDeltaDelayComputeNanoTimeList(),
                getCounterInTimeFrame(),
                totalUpdateCounter,
                getDelayDeltaPingPongMs(),
                requestConnectors,
                getRequestLastHour()
        );
        inSnapshot = false;
        return snapshot;
    }
    
    private int stepAddDeltaDelayComputeNanoTime = 0;

    public synchronized void addDeltaDelayComputeNanoTime(long deltaNanoTime) {
        if (inSnapshot) {
            return;
        }
        if (0 != (stepAddDeltaDelayComputeNanoTime++ % config.stepsAddDelayComputeNanoTime)) {
            return;
        }
        if (deltaDelayComputeNanoTimeList.size() > config.maxDelaysDeltaComputeNanoTime){
            deltaDelayComputeNanoTimeList.removeLast();
        }
        deltaDelayComputeNanoTimeList.addFirst(deltaNanoTime);
    }

    public synchronized void incrementUpdateCounter(){
        if (inSnapshot) {
            return;
        }
        totalUpdateCounter++;
        updateCounterCurrentInFrameTime++;
    }

    public void addOpportunities(Collection<SearchTriangularEngine.Opportunity> opportunities) {
        if (config.mode != Mode.FULL){
            return;
        }
        if (inSnapshot) {
            return;
        }
        this.opportunities.addAll(opportunities);
    }

    /*Connector*/

    @Setter
    private long currentDeltaDelayPingPongNanoTime = -1;

    @Override
    public void addRequestConnector(BaseExchangeConnector.Method method, String request) {
        if (config.mode != Mode.FULL){
            return;
        }
        if (inSnapshot) {
            return;
        }
        requestConnectors.add(new TelemetryRequestConnector(System.currentTimeMillis(), method, request));
    }

    //////////////////
    //////////////////

    @Contract(pure = true)
    private double getDeltaDelayComputeNanoTimeList() {
        if (deltaDelayComputeNanoTimeList.isEmpty()){
            return 0;
        }
        return deltaDelayComputeNanoTimeList.stream().mapToLong(Long::longValue).average().orElseThrow();
    }
    
    @Contract(pure = true)
    private double getCounterInTimeFrame(){
        return (double) (updateCounterPrev * 1000) / (double) (config.timeFrameCounterUpdate);
    }

    @Contract(pure = true)
    private float getDelayDeltaPingPongMs() {
        return currentDeltaDelayPingPongNanoTime / 1_000_000f;
    }
    
    @Contract(pure = true)
    private int getRequestLastHour() {
        long current = System.currentTimeMillis();
        List<TelemetryRequestConnector> requestsFilter = requestConnectors.stream()
                .filter(telemetry -> current - (1000 * 60 * 60) < telemetry.date()).toList();
        return requestsFilter.size();
    }


    @Data
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    public static class TelemetrySnapshot{
        private final double deltaDelayComputeNanoTime;
        private final double updateInOneSecond;
        private final long totalCountUpdates;
        private final float delayPingPongMs;
        private final List<TelemetryRequestConnector> requestConnector;
        private final int requestLastHour;
    }

    @Data
    @Builder
    public static class TelemetryConfig{
        private int maxDelaysDeltaComputeNanoTime;
        private int stepsAddDelayComputeNanoTime;
        @Builder.Default private int timeFrameCounterUpdate = 200;
        @Builder.Default private Mode mode = Mode.FULL;
    }

    public record TelemetryRequestConnector(long date, BaseExchangeConnector.Method method, String request) {}

    public enum Mode{
        FULL,
        MINIMAL
    }
}
