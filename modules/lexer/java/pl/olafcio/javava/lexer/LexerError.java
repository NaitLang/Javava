package pl.olafcio.javava.lexer;

public class LexerError extends Exception {
    private final String filename;
    private final int index;

    public LexerError(String message, String filename, int index) {
        super(message);
        this.filename = filename;
        this.index = index;
    }

    public String getFilename() {
        return filename;
    }

    public int getIndex() {
        return index;
    }
}
