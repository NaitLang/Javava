package pl.olafcio.javava.lexer.types;

import org.jetbrains.annotations.ApiStatus;
import pl.olafcio.javava.lexer.ILexer;
import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Soft;

@ApiStatus.Internal
public interface LXLiteral extends ILexer {
    private boolean isLiteral(char ch) {
        return (ch >= '0' && ch <= '9') ||
               (ch >= 'A' && ch <= 'Z') ||
               (ch >= 'a' && ch <= 'z') ||
               (ch == '_' || ch == '$');
    }

    default boolean handleLiteral() {
        if (!isLiteral((char) peek()))
            return false;

        var out = new StringBuilder();
        while (true) {
            var ch = peek();
            if (!isLiteral((char) ch))
                break;

            out.appendCodePoint(ch);
            next();
        }

        var text = out.toString();
        var kw = Keyword.from(text);

        if (kw == null)
            addToken(new LexerToken.Literal(text));
        else if (kw.getSoft().ordinal() < Soft.NO.ordinal())
            addToken(new LexerToken.SoftKeyword(kw));
        else
            addToken(new LexerToken.Keyword(kw));

        return true;
    }
}
