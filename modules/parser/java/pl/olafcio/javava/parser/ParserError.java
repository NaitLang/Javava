package pl.olafcio.javava.parser;

public class ParserError extends RuntimeException {
    private final String filename;

    public ParserError(String message, String filename) {
        super(message);
        this.filename = filename;
    }

    public String getFilename() {
        return filename;
    }
}
