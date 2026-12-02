package dev.cerez.titan.command.exception;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

@Getter
public class CommandArgumentException extends CommandUserException {

    private final int argumentIndex;

    public CommandArgumentException(int argumentIndex, @Nullable String reason) {
        super(reason);
        this.argumentIndex = argumentIndex;
    }

    public CommandArgumentException(int argumentIndex) {
        super();
        this.argumentIndex = argumentIndex;
    }
}
