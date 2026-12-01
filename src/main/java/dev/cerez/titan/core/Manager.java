package dev.cerez.titan.core;

import dev.cerez.titan.connector.ExchangeConnector;
import dev.cerez.titan.core.managers.EnvironmentManager;
import dev.cerez.titan.utils.Configurable;
import dev.cerez.titan.utils.Identifiable;
import dev.cerez.titan.utils.Nameable;
import dev.cerez.titan.utils.Switch;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public interface Manager<C extends BaseConfig, P extends BasePersistent> extends Configurable<C>, Switch, Nameable, Identifiable {

    @NotNull ExchangeConnector getConnector();

    @NotNull UUID getId();

    @Contract(pure = true)
    EnvironmentManager getEnvironmentManager();
}
