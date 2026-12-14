package pl.olafcio.javava.parser.parts.annotation;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.PXTypeName;
import pl.olafcio.javava.parser.token.TypeName;
import pl.olafcio.javava.parser.token.annotation.constant.*;
import pl.olafcio.javava.parser.token.type.UniqueType;

import java.util.ArrayList;
import java.util.Arrays;

@NotNullByDefault
public interface PXConstant extends IParser, PXTypeName {
    @SuppressWarnings("StatementWithEmptyBody")
    default _Constant handleConstant() {
        var nxt = peek(0);
        if (nxt instanceof LexerToken.String) {
            // String
            return handleStringConstant();
        } else if (nxt instanceof LexerToken.Character) {
            // Char
            return handleCharConstant();
        } else if (nxt instanceof LexerToken.Int) {
            // Int
            return handleIntConstant();
        } else if (nxt instanceof LexerToken.Float) {
            // Float
            return handleFloatConstant();
        } else if (nxt instanceof LexerToken.Double) {
            // Double
            return handleDoubleConstant();
        } else if (nxt instanceof LexerToken.Long) {
            // Long
            return handleLongConstant();
        } else if (nxt.equals(new LexerToken.Operator(Op.LCURLY))) {
            // Array
            return handleArrayConstant();
        } else {
            // Type
            var typeName = handleTypeName();

            _Constant constant;

                 if ((constant = handleTypeConstant(typeName)) != null);
            else if ((constant = handleEnumConstant(typeName)) != null);
            else
                throw constructError("Expected constant");

            return constant;
        }
    }

    default StringConstant handleStringConstant() {
        return new StringConstant(consume(LexerToken.String.class).value());
    }

    default CharConstant handleCharConstant() {
        return new CharConstant(consume(LexerToken.Character.class).value());
    }

    default IntConstant handleIntConstant() {
        return new IntConstant(consume(LexerToken.Int.class).value());
    }

    default FloatConstant handleFloatConstant() {
        return new FloatConstant(consume(LexerToken.Float.class).value());
    }

    default DoubleConstant handleDoubleConstant() {
        return new DoubleConstant(consume(LexerToken.Double.class).value());
    }

    default LongConstant handleLongConstant() {
        return new LongConstant(consume(LexerToken.Long.class).value());
    }

    default ArrayConstant handleArrayConstant() {
        require(new LexerToken.Operator(Op.LCURLY));

        var values = new ArrayList<_Constant>();
        var first = true;

        while (!now(new LexerToken.Operator(Op.RCURLY))) {
            if (first)
                first = false;
            else
                require(new LexerToken.Operator(Op.COMMA));

            values.add(handleConstant());
        }

        return new ArrayConstant(values);
    }

    @Nullable
    default TypeConstant handleTypeConstant(TypeName typeName) {
        if (!now(new LexerToken.Operator(Op.DOT), new LexerToken.Keyword(Keyword.CLASS)))
            return null;

        return new TypeConstant(typeName);
    }

    @Nullable
    default EnumConstant handleEnumConstant(TypeName typeName) {
        if (typeName instanceof UniqueType uniq) {
            var parts = uniq.name();
            if (parts.length > 1)
                return new EnumConstant(
                        new UniqueType(
                                          Arrays.stream(parts)
                                                .limit(parts.length - 1)
                                                .toArray(String[]::new)
                                      ),

                        parts[parts.length - 1]
                );
        } else if (now(new LexerToken.Operator(Op.DOT))) {
            var element = consumeSoft(Soft.METHOD_AND_FIELD);

            return new EnumConstant(typeName, element);
        }

        return null;
    }
}
