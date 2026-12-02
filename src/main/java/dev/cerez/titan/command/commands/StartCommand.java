package dev.cerez.titan.command.commands;

import dev.cerez.titan.command.Arguments;
import dev.cerez.titan.command.BaseCommand;
import dev.cerez.titan.command.exception.ReferenceNotFoundException;
import dev.cerez.titan.core.Manager;
import dev.cerez.titan.core.managers.EnvironmentManager;
import dev.cerez.titan.utils.Utils;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class StartCommand extends BaseCommand {

    public StartCommand(EnvironmentManager environmentManager) {
        super("start", "str", environmentManager);
    }

    @Override
    protected void execute(@NotNull Arguments args) {
        args.minLength(1);
        String managerString = args.get(0);
        Manager<?, ?> managerManager;
        if (Utils.isValidUUID(managerString)){
            UUID uuidManager = UUID.fromString(managerString);
            managerManager = this.environmentManager.getManager(uuidManager);
        }else managerManager = this.environmentManager.getManager(managerString);

        if (managerManager == null)
            throw new ReferenceNotFoundException(0, "No encontró el manager con la referencia: %s".formatted(managerString));

        managerManager.start();
    }
}
