package dev.cerez.titan.command.commands;

import dev.cerez.titan.command.Arguments;
import dev.cerez.titan.command.BaseCommand;
import dev.cerez.titan.command.exception.CommandUserException;
import dev.cerez.titan.core.managers.EnvironmentManager;
import org.jetbrains.annotations.NotNull;

public class EchoDiscord extends BaseCommand {
    public EchoDiscord(EnvironmentManager environmentManager) {
        super("echoDiscord", "ed", environmentManager);
    }

    @Override
    protected void execute(@NotNull Arguments args) throws CommandUserException {
        environmentManager.getDiscordConnector().sendMessage(args.get(0));
    }
}
