package pl.olafcio.javava.parser.parts.member;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.PXPremature;
import pl.olafcio.javava.parser.parts.PXTypeUse;
import pl.olafcio.javava.parser.parts.PXVisibility;
import pl.olafcio.javava.parser.token.members.Method;
import pl.olafcio.javava.parser.token.parameters.argument.Argument;
import pl.olafcio.javava.parser.token.parameters.argument.Arguments;
import pl.olafcio.javava.parser.token.statement.Body;

public interface PXMethod extends IParser, PXPremature, PXVisibility, PXTypeUse {
    default Method handleMethod(PrematureMember member) {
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

        var body = new Body();
        require(new LexerToken.Operator(Op.LCURLY));
        //TODO Code
        require(new LexerToken.Operator(Op.RCURLY));

        try (
                // This looks fucking ugly vro
                final var __ = member.restrictKeywords()
        ) {
            return new Method(member.name(),
                              member.is(Keyword.SYNCHRONIZED), member.is(Keyword.STATIC), member.is(Keyword.FINAL),
                              member.is(Keyword.STRICTFP), member.is(Keyword.ABSTRACT), member.is(Keyword.NATIVE),
                              member.type(),
                              args,
                              member.generics(),
                              body,
                              member.visibility(),
                              member.annotations());
        }
    }
}
