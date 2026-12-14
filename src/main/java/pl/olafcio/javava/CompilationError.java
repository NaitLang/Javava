package pl.olafcio.javava;

public class CompilationError extends RuntimeException {
    public CompilationError(String message) {
        super(message);
    }
    public CompilationError(String message, Throwable parent) {
        super(message, parent);
    }
}
