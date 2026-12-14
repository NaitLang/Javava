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
import pl.olafcio.javava.parser.parts.parameter.PXGenerics;
import pl.olafcio.javava.parser.token.Element;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.member.EnumMember;
import pl.olafcio.javava.parser.token.members.EnumConstant;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public interface PXEnum extends IParser, PXKeyword, PXVisibility, PXGenerics, PXTypeUse, PXMethod, PXModifier, PXPremature, PXMemberBody {
    Modifiers MODIFIERS = new Modifiers(Keyword.STATIC, Keyword.STRICTFP);

    default Element.Enum handleEnum(Annotations annotations) {
        if (!willEncounter(new LexerToken.SoftKeyword(Keyword.ENUM), tok -> !(tok instanceof LexerToken.Operator)))
            return null;

        var visibility = handleVisibility();

        collectKeywords(MODIFIERS, annotations);
        require(new LexerToken.SoftKeyword(Keyword.ENUM));

        var name = consumeSoft(Soft.YES);

        var _implements = new ArrayList<TypeUse>();
        if (now(new LexerToken.Keyword(Keyword.IMPLEMENTS))) {
            do {
                _implements.add(handleTypeUse());
            } while (now(new LexerToken.Operator(Op.COMMA)));
        }

        require(new LexerToken.Operator(Op.LCURLY));

        //TODO Body
        var subclasses = new ArrayList<Element>();
        var members = new ArrayList<EnumMember>();

        handleEnumMembers(subclasses, members);

        return new Element.Enum(visibility,
                                name, _implements,
                                MODIFIERS.get(Keyword.STRICTFP),
                                members, annotations,
                                subclasses);
    }

    default void handleEnumMembers(ArrayList<Element> subclasses, ArrayList<EnumMember> members) {
        if (handleEnumConstants(members))
            return;

        handleMembers(subclasses, members,
                      true, false, true);
    }

    default boolean handleEnumConstants(List<EnumMember> members) {
        var first = true;

        while (true) {
            if (now(new LexerToken.Operator(Op.SEMICOLON)))
                break;
            else if (now(new LexerToken.Operator(Op.RCURLY)))
                return true;
            else if (first)
                first = false;
            else
                require(new LexerToken.Operator(Op.COMMA));

            var memberAnnotations = handleAnnotations();
            var name = consumeSoft(Soft.YES);

            if (now(new LexerToken.Operator(Op.LPAREN))) {
                //TODO Enum member parameters
                require(new LexerToken.Operator(Op.RPAREN));
            }

            members.add(new EnumConstant(name, Optional.empty(), memberAnnotations));
        }

        return false;
    }

    Element handleElement(Annotations annotations);
}
