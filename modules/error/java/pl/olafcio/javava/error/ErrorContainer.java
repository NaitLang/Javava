package pl.olafcio.javava.error;

public abstract class ErrorContainer<X extends Throwable> implements IErrorContainer {
    private final IErrorReporter reporter;

    public ErrorContainer() {
        this.reporter = new ErrorCollection();
    }

    public ErrorContainer(IErrorReporter reporter) {
        this.reporter = reporter;
    }

    @Override
    public final IErrorReporter getErrorReporter() {
        return reporter;
    }

    @Override
    public final void addError(String error) {
        reporter.addError(constructError(error));
    }

    @Override
    public final void addWarning(String error) {
        reporter.addWarning(constructError(error));
    }

    @Override
    public abstract X constructError(String message);
}
