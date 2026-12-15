package pl.olafcio.javava.parser.parts.element;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.PXMemberBody;
import pl.olafcio.javava.parser.parts.PXPremature;
import pl.olafcio.javava.parser.parts.PXTypeUse;
import pl.olafcio.javava.parser.parts.PXVisibility;
import pl.olafcio.javava.parser.parts.keyword.PXKeyword;
import pl.olafcio.javava.parser.parts.keyword.PXModifier;
import pl.olafcio.javava.parser.parts.member.PXMethod;
import pl.olafcio.javava.parser.parts.member.PXRecordComponent;
import pl.olafcio.javava.parser.parts.parameter.PXGenerics;
import pl.olafcio.javava.parser.token.Element;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.member.RecordMember;
import pl.olafcio.javava.parser.token.members.RecordComponent;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.ArrayList;

public interface PXRecord extends IParser, PXKeyword, PXVisibility, PXGenerics, PXTypeUse, PXMethod, PXModifier, PXPremature, PXMemberBody, PXRecordComponent {
    Modifiers MODIFIERS = new Modifiers(Keyword.STRICTFP);

    default Element.Record handleRecord(Annotations annotations) {
        if (!willEncounter(new LexerToken.SoftKeyword(Keyword.RECORD), tok -> !(tok instanceof LexerToken.Operator)))
            return null;

        var visibility = handleVisibility();

        collectKeywords(MODIFIERS, annotations);
        require(new LexerToken.SoftKeyword(Keyword.RECORD));

        var name = consumeSoft(Soft.YES);
        var generics = handleGenerics();

        require(new LexerToken.Operator(Op.LPAREN));

        var members = new ArrayList<RecordMember>();
        var first = true;

        while (!now(new LexerToken.Operator(Op.RPAREN))) {
            if (first)
                first = false;
            else
                require(new LexerToken.Operator(Op.COMMA));

            var memberAnnotations = handleAnnotations();
            var memberPremature = handlePrematureMember(memberAnnotations);

            members.add(handleRecordComponent(memberPremature));
        }

        var _implements = new ArrayList<TypeUse>();
        if (now(new LexerToken.Keyword(Keyword.IMPLEMENTS))) {
            do {
                _implements.add(handleTypeUse());
            } while (now(new LexerToken.Operator(Op.COMMA)));
        }

        require(new LexerToken.Operator(Op.LCURLY));

        var subclasses = new ArrayList<Element>();

        handleMembers(subclasses, members,
                      true, false, false);

        return new Element.Record(visibility,
                                  name, _implements,
                                  MODIFIERS.get(Keyword.STRICTFP),
                                  members,
                                  annotations, generics,
                                  subclasses);
    }

    Element handleElement(Annotations annotations);
}
