package pl.olafcio.javava.error;

public interface IErrorReporter {
    /**
     * Reports the specified error.
     */
    void addError(Throwable error);

    /**
     * Reports the specified error but doesn't fail completion.
     */
    void addWarning(Throwable error);
}
