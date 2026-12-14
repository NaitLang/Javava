package pl.olafcio.javava.error;

public interface IErrorContainer {
    /**
     * Returns the error reporter object.
     */
    IErrorReporter getErrorReporter();

    /**
     * Creates an error with the given message and adds it to the {@linkplain #getErrorReporter() error reporter}.
     */
    void addError(String error);

    /**
     * Creates a warning with the given message and adds it to the {@linkplain #getErrorReporter() error reporter}.
     */
    void addWarning(String error);

    /**
     * Constructs an error with the given message.<br/>
     * This should only be used when you want to throw.
     */
    Throwable constructError(String message);
}
