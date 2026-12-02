package dev.cerez.titan.command.exception;

public class ReferenceNotFoundException extends CommandArgumentException {
    public ReferenceNotFoundException(int indexArgument, String reason) {
        super(indexArgument, reason);
    }

    public ReferenceNotFoundException(int indexArgument) {
        super(indexArgument);
    }
}
