package pl.olafcio.javava.lexer.types;

import org.jetbrains.annotations.ApiStatus;
import pl.olafcio.javava.lexer.ILexer;
import pl.olafcio.javava.lexer.token.LexerToken;

@ApiStatus.Internal
public interface LXString extends ILexer {
    private String backslash(int value) {
             if (value == 'n') return "\n";
        else if (value == 'r') return "\r";
        else if (value == 'b') return "\b";
        else if (value == 'f') return "\f";
        else if (value == 't') return "\t";
        else if (value == 'a') return "\007";
        else if (value == 'v') return "\013";
        else {
            addError("Invalid backslash escape sequence '\\" + value + "'");
            return "";
        }
    }

    default boolean handleString() {
        if (peek() != '"')
            return false;

        next();

        var out = new StringBuilder();
        while (true) {
            if (now('"'))
                break;
            else if (now('\\'))
                out.append(backslash(consume()));
            else
                out.appendCodePoint(consume());
        }

        addToken(new LexerToken.String(out.toString()));

        return true;
    }
}
