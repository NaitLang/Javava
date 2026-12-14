package pl.olafcio.javava.lexer;

import pl.olafcio.javava.error.ErrorContainer;
import pl.olafcio.javava.error.IErrorReporter;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.types.*;

import java.util.ArrayList;
import java.util.List;

public class Lexer extends ErrorContainer<LexerError> implements ILexer, LXString, LXNumber, LXLiteral, LXOperator, LXChar {
    // Input
    private final int[] codepoints;
    private final String filename;
    // Progress
    private int index = 0;
    // Output
    private final ArrayList<LexerToken> output
            = new ArrayList<>();

    public Lexer(String input, String filename) {
        this.codepoints = input.codePoints().toArray();
        this.filename = filename;
    }

    public Lexer(String input, String filename, IErrorReporter reporter) {
        super(reporter);
        this.codepoints = input.codePoints().toArray();
        this.filename = filename;
    }

    @Override
    public LexerError constructError(String message) {
        return new LexerError(message, filename, index);
    }

    @Override
    public final int consume() {
        return codepoints[index++];
    }

    @Override
    public final int peek(int offset) {
        return codepoints[index + offset];
    }

    @Override
    public final int peek() {
        return codepoints[index];
    }

    @Override
    public final boolean now(char value) {
        if (peek() == value) {
            index++;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public final boolean now(String value) {
        char[] chars = value.toCharArray();
        int i = 0;

        for (char ch : chars)
            if (peek(i++) != ch)
                return false;

        index += i;

        return true;
    }

    @Override
    public final boolean reachedEOF() {
        return index >= codepoints.length;
    }

    @Override
    public final void next() {
        index++;
    }

    @Override
    public final void addToken(LexerToken token) {
        output.add(token);
    }

    @SuppressWarnings("StatementWithEmptyBody")
    public List<LexerToken> run() {
        while (!reachedEOF()) {
                 if (handleString());
            else if (handleChar());
            else if (handleNumber());
            else if (now("//"))
                while (!now('\n'))
                    next();
            else if (now("/*"))
                while (!now("*/"))
                    next();
            else if (handleLiteral());
            else if (handleOperator());
            else if (handleWhitespace());
            else
                addError("Unexpected token '%s'".formatted(consume()));
        }

        return output;
    }

    private boolean handleWhitespace() {
        return now('\r') || now('\n') || now(' ') || now('\t');
    }
}
