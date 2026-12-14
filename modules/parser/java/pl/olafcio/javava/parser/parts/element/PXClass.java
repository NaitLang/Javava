package pl.olafcio.javava.parser.parts.element;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.PXMemberBody;
import pl.olafcio.javava.parser.parts.PXPremature;
import pl.olafcio.javava.parser.parts.keyword.PXKeyword;
import pl.olafcio.javava.parser.parts.PXTypeUse;
import pl.olafcio.javava.parser.parts.PXVisibility;
import pl.olafcio.javava.parser.parts.keyword.PXModifier;
import pl.olafcio.javava.parser.parts.member.PXMethod;
import pl.olafcio.javava.parser.parts.parameter.PXGenerics;
import pl.olafcio.javava.parser.token.Element;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.member.ClassMember;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.ArrayList;
import java.util.Optional;

public interface PXClass extends IParser, PXKeyword, PXVisibility, PXGenerics, PXTypeUse, PXMethod, PXModifier, PXPremature, PXMemberBody {
    Modifiers MODIFIERS = new Modifiers(Keyword.FINAL, Keyword.STATIC, Keyword.NON_SEALED, Keyword.SEALED, Keyword.STRICTFP,
                                        Keyword.ABSTRACT);

    default Element.Class handleClass(Annotations annotations) {
        if (!willEncounter(new LexerToken.SoftKeyword(Keyword.CLASS), tok -> !(tok instanceof LexerToken.Operator)))
            return null;

        var visibility = handleVisibility();

        collectKeywords(MODIFIERS, annotations);
        require(new LexerToken.SoftKeyword(Keyword.CLASS));

        var name = consumeSoft(Soft.YES);
        var generics = handleGenerics();

        var _extends = (now(new LexerToken.Keyword(Keyword.EXTENDS))
                                ? Optional.of(handleTypeUse(this::handleTypeUnique))
                                : Optional.<TypeUse>empty());

        var _implements = new ArrayList<TypeUse>();
        if (now(new LexerToken.Keyword(Keyword.IMPLEMENTS))) {
            do {
                _implements.add(handleTypeUse());
            } while (now(new LexerToken.Operator(Op.COMMA)));
        }

        ArrayList<TypeUse> _permits;

        if (now(new LexerToken.Keyword(Keyword.PERMITS))) {
            _permits = new ArrayList<>();

            do {
                _permits.add(handleTypeUse());
            } while (now(new LexerToken.Operator(Op.COMMA)));
        } else {
            _permits = null;
        }

        require(new LexerToken.Operator(Op.LCURLY));

        //TODO Body
        var subclasses = new ArrayList<Element>();
        var members = new ArrayList<ClassMember>();

        handleMembers(subclasses, members,
                      true, false, true);

        return new Element.Class(visibility,
                                 name, _extends, _implements, _permits,
                                 MODIFIERS.get(Keyword.STATIC), MODIFIERS.get(Keyword.FINAL), MODIFIERS.get(Keyword.NON_SEALED),
                                 MODIFIERS.get(Keyword.SEALED), MODIFIERS.get(Keyword.STRICTFP), MODIFIERS.get(Keyword.ABSTRACT),
                                 members, subclasses,
                                 annotations, generics);
    }

    Element handleElement(Annotations annotations);
}
