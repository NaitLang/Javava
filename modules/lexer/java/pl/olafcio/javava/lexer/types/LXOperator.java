package pl.olafcio.javava.lexer.types;

import org.jetbrains.annotations.ApiStatus;
import pl.olafcio.javava.lexer.ILexer;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;

@ApiStatus.Internal
public interface LXOperator extends ILexer {
    default boolean handleOperator() {
        for (var op : Op.values()) {
            if (now(op.getCodeValue())) {
                addToken(new LexerToken.Operator(op));
                return true;
            }
        }

        return false;
    }
}
