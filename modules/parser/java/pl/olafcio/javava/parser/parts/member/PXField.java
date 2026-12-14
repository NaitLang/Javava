package pl.olafcio.javava.parser.parts.member;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.PXPremature;
import pl.olafcio.javava.parser.parts.PXTypeUse;
import pl.olafcio.javava.parser.parts.PXVisibility;
import pl.olafcio.javava.parser.token.members.Field;

import java.util.Optional;

public interface PXField extends IParser, PXPremature, PXVisibility, PXTypeUse {
    default Field handleField(PrematureMember member) {
        if (!member.generics().isEmpty())
            addError("A field may not have generics ('%s')".formatted(member.name()));

        member.setType(handleTypeUsePostfix(member.type()));

        require(new LexerToken.Operator(Op.SEMICOLON));

        try (
                // This looks fucking ugly vro
                final var __ = member.restrictKeywords()
        ) {
            return new Field(member.name(),
                             member.is(Keyword.STATIC), member.is(Keyword.FINAL),
                             member.is(Keyword.STRICTFP), member.is(Keyword.VOLATILE), member.is(Keyword.TRANSIENT),
                             member.type(),
                             Optional.empty(),
                             member.visibility(),
                             member.annotations());
        }
    }
}
