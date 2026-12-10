package dev.cerez.titan.command.commands;

import dev.cerez.titan.command.Arguments;
import dev.cerez.titan.command.BaseCommand;
import dev.cerez.titan.command.exception.CommandUserException;
import dev.cerez.titan.core.managers.EnvironmentManager;
import org.jetbrains.annotations.NotNull;

public class SetConfig extends BaseCommand {
    public SetConfig(EnvironmentManager environmentManager) {
        super("setConfig", "stc", environmentManager);
    }

    @Override
    protected void execute(@NotNull Arguments args) throws CommandUserException {
        args.minLength(2);

    }
}
