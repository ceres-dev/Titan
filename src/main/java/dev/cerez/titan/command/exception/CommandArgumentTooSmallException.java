package dev.cerez.titan.command.exception;

import lombok.Getter;

@Getter
public class CommandArgumentTooSmallException extends CommandUserException  {

    private final int currentLeng;
    private final int requiredLeng;

    public CommandArgumentTooSmallException(int currentLeng, int requiredLeng, String reason) {
        super(reason);
        this.currentLeng = currentLeng;
        this.requiredLeng = requiredLeng;
    }
}
