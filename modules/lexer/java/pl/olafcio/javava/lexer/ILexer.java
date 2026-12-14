package pl.olafcio.javava.lexer;

import pl.olafcio.javava.error.IErrorContainer;
import pl.olafcio.javava.lexer.token.LexerToken;

public interface ILexer extends IErrorContainer {
    /**
     * Returns the current character and increases the index.
     */
    int consume();

    /**
     * Returns the current+{@code offset} character.
     */
    int peek(int offset);

    /**
     * Returns the current character.
     */
    int peek();

    /**
     * Returns whether the specified character is present, and if yes, increases the index.
     */
    boolean now(char value);

    /**
     * Returns whether the specified string is present, and if yes, increases the index by its length.
     */
    boolean now(String value);

    /**
     * Returns whether any characters are left.
     */
    boolean reachedEOF();

    /**
     * Increases the index.
     */
    void next();

    /**
     * Appends the specified token to the output.
     */
    void addToken(LexerToken token);
}
