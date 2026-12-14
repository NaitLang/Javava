package pl.olafcio.javava.error;

import java.util.ArrayList;
import java.util.List;

public final class ErrorCollection implements IErrorReporter {
    private final ArrayList<Throwable> errors
            = new ArrayList<>();

    private boolean failed = false;

    @Override
    public void addError(Throwable error) {
        errors.add(error);
        failed = true;
    }

    @Override
    public void addWarning(Throwable error) {
        errors.add(error);
    }

    public List<Throwable> getErrors() {
        return errors;
    }

    public boolean isFailed() {
        return failed;
    }
}
