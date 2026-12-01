package dev.cerez.titan.utils.telemtry;

import dev.cerez.titan.connector.BaseExchangeConnector;
import dev.cerez.titan.utils.Snapshot;

public interface TelemetryConnector extends Snapshot<TelemetryCollector.TelemetrySnapshot> {

    void addRequestConnector(BaseExchangeConnector.Method method, String finalUrl);

    void setCurrentDeltaDelayPingPongNanoTime(long deltaNanoTime);
}
