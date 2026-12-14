package pl.olafcio.javava.parser.parts.member;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.PXPremature;
import pl.olafcio.javava.parser.parts.PXTypeUse;
import pl.olafcio.javava.parser.parts.PXVisibility;
import pl.olafcio.javava.parser.parts.annotation.PXConstant;
import pl.olafcio.javava.parser.token.Visibility;
import pl.olafcio.javava.parser.token.annotation.constant._Constant;
import pl.olafcio.javava.parser.token.members.AnnotationProperty;
import pl.olafcio.javava.parser.token.parameters.argument.Argument;
import pl.olafcio.javava.parser.token.parameters.argument.Arguments;

import java.util.Optional;

public interface PXAnnotationProperty extends IParser, PXPremature, PXVisibility, PXTypeUse, PXConstant {
    default AnnotationProperty handleAnnotationProperty(PrematureMember member) {
        if (!now(new LexerToken.Operator(Op.LPAREN)))
            return null;

//        member.restrictModifiers(Keyword.SYNCHRONIZED, Keyword.STATIC, Keyword.FINAL, Keyword.STRICTFP, Keyword.ABSTRACT,
//                                 Keyword.NATIVE);

        var args = new Arguments();
        var first = true;

        while (!now(new LexerToken.Operator(Op.RPAREN))) {
            if (first)
                first = false;
            else
                require(new LexerToken.Operator(Op.COMMA));

            var annotations = handleAnnotations();
            var type = handleTypeUse();
            var name = consumeSoft(Soft.YES);

            args.put(name, new Argument(name, type, annotations));
        }

        member.setType(handleTypeUsePostfix(member.type()));

        var value = now(new LexerToken.Keyword(Keyword.DEFAULT))
                        ? Optional.of(handleConstant())
                        : Optional.<_Constant>empty();

        require(new LexerToken.Operator(Op.SEMICOLON));

        if (member.visibility() != Visibility.PUBLIC && member.visibility() != Visibility.PACKAGE_PRIVATE)
            addError("Annotation property may not have a visibility other than 'public'");

        if (!member.generics().isEmpty())
            addError("Annotation property may not have generics");

        if (!args.isEmpty())
            addError("Annotation property may not have arguments");

        try (
                // This looks fucking ugly vro
                final var __ = member.restrictKeywords()
        ) {
            return new AnnotationProperty(member.name(),
                                          member.type(),
                                          value,
                                          member.annotations());
        }
    }
}
