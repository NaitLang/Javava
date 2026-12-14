package pl.olafcio.javava.lexer.types;

import org.apache.commons.lang3.CharUtils;
import org.jetbrains.annotations.ApiStatus;
import pl.olafcio.javava.lexer.ILexer;
import pl.olafcio.javava.lexer.token.LexerToken;

@ApiStatus.Internal
public interface LXNumber extends ILexer {
    default boolean handleNumber() {
        if (!CharUtils.isAsciiNumeric((char) peek()))
            return false;

        int radix = this.now("0o") ? 7  :
                    this.now("0x") ? 16 :
                                           10;

        var out = new StringBuilder();
        while (true) {
            var ch = peek();
            if (!CharUtils.isAsciiNumeric((char) ch))
                break;

            out.appendCodePoint(ch);
            next();
        }

        var ignoreRadix = false;

        if (now('l') || now('L'))
            addToken(new LexerToken.Long(Long.parseLong(out.toString(), radix)));
        else if (ignoreRadix = (now('f') || now('F')))
            addToken(new LexerToken.Float(Float.parseFloat(out.toString())));
        else if (ignoreRadix = (now('d') || now('D')))
            addToken(new LexerToken.Double(Double.parseDouble(out.toString())));
        else
            addToken(new LexerToken.Int(Integer.parseInt(out.toString(), radix)));

        if (ignoreRadix && radix != 10)
            addError("Cannot use 0x/0o with float/double");

        return true;
    }
}
