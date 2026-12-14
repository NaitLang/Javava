package pl.olafcio.javava.lexer.types;

import org.jetbrains.annotations.ApiStatus;
import pl.olafcio.javava.lexer.ILexer;
import pl.olafcio.javava.lexer.token.LexerToken;

@ApiStatus.Internal
public interface LXChar extends ILexer {
    private char backslash(int value) {
             if (value == 'n') return '\n';
        else if (value == 'r') return '\r';
        else if (value == 'b') return '\b';
        else if (value == 'f') return '\f';
        else if (value == 't') return '\t';
        else if (value == 'a') return '\007';
        else if (value == 'v') return '\013';
        else {
            addError("Invalid backslash escape sequence '\\" + value + "'");
            return '❓';
        }
    }

    default boolean handleChar() {
        if (peek() != '\'')
            return false;

        next();

        var ch = consume();
        var trailing = 0;

        while (true) {
            if (now('\'')) {
                break;
            } else {
                trailing++;
                next();
            }
        }

        if (!Character.isBmpCodePoint(ch))
            addError("Non-single codepoint encountered in character literal: '%s'".formatted(Character.toString(ch)));

        if (trailing > 0)
            addError("Expected single character, got %d trailing".formatted(trailing));

        addToken(new LexerToken.Character((char) ch));

        return true;
    }
}
