package pl.olafcio.javava.parser.parts.parameter;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.PXTypeUse;
import pl.olafcio.javava.parser.parts.annotation.PXAnnotations;
import pl.olafcio.javava.parser.token.parameters.generic.Generic;
import pl.olafcio.javava.parser.token.parameters.generic.Generics;

public interface PXGenerics extends IParser, PXAnnotations, PXTypeUse {
    default Generics handleGenerics() {
        var map = new Generics();

        if (now(new LexerToken.Operator(Op.LANGLE))) {
            var first = true;

            do {
                if (first) {
                    first = false;
                } else {
                    require(new LexerToken.Operator(Op.COMMA));
                }

                var annotations = handleAnnotations();
                var name = consumeSoft(Soft.YES);

                var _extends = now(new LexerToken.SoftKeyword(Keyword.EXTENDS))
                                    ? handleTypeUse()
                                    : null;

                if (map.containsKey(name))
                    addError("Duplicate generic type '%s'".formatted(name));
                else
                    map.put(name, _extends == null
                                    ? new Generic(name, annotations)
                                    : new Generic.Extending(name, annotations, _extends)
                    );
            } while (!now(new LexerToken.Operator(Op.RANGLE)));
        }

        return map;
    }
}
