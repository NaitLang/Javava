package pl.olafcio.javava.parser.parts.keyword;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.token.annotation.Annotations;

public interface PXModifier extends IParser, PXKeyword {
    static final Modifiers MEMBER_MODIFIERS = new Modifiers(Keyword.ABSTRACT, Keyword.FINAL, Keyword.STATIC,
                                                            Keyword.VOLATILE, Keyword.SYNCHRONIZED, Keyword.DEFAULT,
                                                            Keyword.NATIVE, Keyword.SEALED, Keyword.STRICTFP,
                                                            Keyword.TRANSIENT);

    default Modifiers collectModifiers() {
        collectKeywords(MEMBER_MODIFIERS);

        return MEMBER_MODIFIERS;
    }

    default Modifiers collectModifiers(Annotations annotations) {
        collectKeywords(MEMBER_MODIFIERS, annotations);

        return MEMBER_MODIFIERS;
    }
}
