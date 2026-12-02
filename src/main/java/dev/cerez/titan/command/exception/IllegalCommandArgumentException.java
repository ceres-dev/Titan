package dev.cerez.titan.command.exception;

public class IllegalCommandArgumentException extends CommandArgumentException {

    public IllegalCommandArgumentException(int indexArgument, String reason) {
      super(indexArgument, reason);
    }

    public IllegalCommandArgumentException(int indexArgument) {
      super(indexArgument);
    }
}
