package pl.olafcio.javava.parser.parts;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.token.Visibility;

public interface PXVisibility extends IParser {
    default Visibility handleVisibility() {
        if (now(new LexerToken.SoftKeyword(Keyword.PUBLIC))) {
            return Visibility.PUBLIC;
        } else if (now(new LexerToken.SoftKeyword(Keyword.PROTECTED))) {
            return Visibility.PROTECTED;
        } else if (now(new LexerToken.SoftKeyword(Keyword.PRIVATE))) {
            return Visibility.PRIVATE;
        } else {
            return Visibility.PACKAGE_PRIVATE;
        }
    }

    default boolean isValidElementVisibility(LexerToken token) {
        return token instanceof LexerToken.SoftKeyword(Keyword value) && (
                       value == Keyword.PUBLIC ||
                       value == Keyword.PROTECTED ||
                       value == Keyword.PRIVATE
               );
    }
}
