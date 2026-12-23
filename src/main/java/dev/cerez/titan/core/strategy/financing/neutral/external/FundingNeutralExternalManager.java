package dev.cerez.titan.core.strategy.financing.neutral.external;

import dev.cerez.titan.connector.ExchangeConnector;
import dev.cerez.titan.core.BaseConfig;
import dev.cerez.titan.core.PersistentNope;
import dev.cerez.titan.core.StrategyManager;
import dev.cerez.titan.storage.StorageProfiler;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import org.jetbrains.annotations.NotNull;

public class FundingNeutralExternalManager extends StrategyManager<FundingNeutralExternalManager.FundingNeutralExternalConfig, PersistentNope> {


    public FundingNeutralExternalManager(@NotNull StorageProfiler<FundingNeutralExternalConfig, PersistentNope> storageManager, @NotNull ExchangeConnector connector) {
        super(storageManager, connector);
    }

    @Override
    protected void internalStart() {

    }

    @Override
    protected void internalStop() {

    }

    @EqualsAndHashCode(callSuper = true)
    @SuperBuilder
    @Data
    public static class FundingNeutralExternalConfig extends BaseConfig {

    }

}
