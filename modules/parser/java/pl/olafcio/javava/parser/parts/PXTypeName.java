package pl.olafcio.javava.parser.parts;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.token.TypeName;
import pl.olafcio.javava.parser.token.type.ArrayType;
import pl.olafcio.javava.parser.token.type.PrimitiveType;
import pl.olafcio.javava.parser.token.type.UniqueType;

import java.util.ArrayList;

@NotNullByDefault
public interface PXTypeName extends IParser {
    @SuppressWarnings("StatementWithEmptyBody")
    default TypeName handleTypeName() {
        TypeName type;

        if ((type = handleTypePrimitive()) != null);
        else type = handleTypeUnique();

        while (encounteringTypeNameArray()) {
            type = handleTypeNameArray(type);
        }

        return type;
    }

    @Nullable
    default PrimitiveType handleTypePrimitive() {
        var values = PrimitiveType.values();

        for (var val : values) {
            LexerToken tx;

            var kw = val.getKeyword();
            if (kw.getSoft().ordinal() <= Soft.METHOD_ONLY.ordinal()) {
                tx = new LexerToken.SoftKeyword(kw);
            } else {
                tx = new LexerToken.Keyword(kw);
            }

            if (now(tx))
                return val;
        }

        return null;
    }

    default UniqueType handleTypeUnique() {
        return new UniqueType(handleTypeLocation());
    }

    default String[] handleTypeLocation() {
        var value = new ArrayList<String>();

        value.add(consume(LexerToken.Literal.class).value());

        while (
                peek(0).equals(new LexerToken.Operator(Op.DOT)) &&
                (
                        peek(1) instanceof LexerToken.Literal ||
                        (
                            (
                                peek(1) instanceof LexerToken.SoftKeyword ||
                                peek(1) instanceof LexerToken.Keyword
                            ) &&
                            ((LexerToken.AnyKeyword) peek(1)).value() instanceof Keyword kw &&
                            (
                                kw.getSoft() == Soft.YES ||
                                (
                                    kw.getSoft() != Soft.NEVER &&
                                    peek(2).equals(new LexerToken.Operator(Op.DOT)) &&
                                    peek(3) instanceof LexerToken.Literal
                                )
                            )
                        )
                )
        ) {
            next();

            value.add(consumeSoft());
        }

        return value.toArray(String[]::new);
    }

    default boolean encounteringTypeNameArray() {
        return now(new LexerToken.Operator(Op.LSQUARE));
    }

    default TypeName handleTypeNameArray(TypeName type) {
        require(new LexerToken.Operator(Op.RSQUARE));

        return new ArrayType(type);
    }
}
