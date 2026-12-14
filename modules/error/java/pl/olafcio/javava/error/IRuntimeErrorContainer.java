package pl.olafcio.javava.error;

public interface IRuntimeErrorContainer extends IErrorContainer {
    /**
     * Constructs an error with the given message.<br/>
     * This should only be used when you want to throw.
     */
    RuntimeException constructError(String message);
}
