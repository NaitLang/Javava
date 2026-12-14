package pl.olafcio.javava.parser.parts.element;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.PXMemberBody;
import pl.olafcio.javava.parser.parts.PXTypeUse;
import pl.olafcio.javava.parser.parts.PXVisibility;
import pl.olafcio.javava.parser.parts.keyword.PXKeyword;
import pl.olafcio.javava.parser.parts.keyword.PXModifier;
import pl.olafcio.javava.parser.parts.member.PXMethod;
import pl.olafcio.javava.parser.parts.parameter.PXGenerics;
import pl.olafcio.javava.parser.token.Element;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.member.AnnotationMember;

import java.util.ArrayList;

public interface PXAnnotation extends IParser, PXKeyword, PXVisibility, PXGenerics, PXTypeUse, PXMethod, PXModifier, PXMemberBody {
    Modifiers MODIFIERS = new Modifiers(Keyword.STATIC, Keyword.STRICTFP);

    default Element.Annotation handleAnnotation(Annotations annotations) {
        if (!willEncounter(
                tok -> !(tok instanceof LexerToken.Operator(Op value)) || value == Op.AT,
                new LexerToken.Operator(Op.AT), new LexerToken.SoftKeyword(Keyword.INTERFACE)
        ))
            return null;

        var visibility = handleVisibility();

        require(new LexerToken.Operator(Op.AT));
        require(new LexerToken.SoftKeyword(Keyword.INTERFACE));

        var name = consumeSoft(Soft.YES);

        require(new LexerToken.Operator(Op.LCURLY));

        var subclasses = new ArrayList<Element>();
        var members = new ArrayList<AnnotationMember>();

        handleAnnotationBody(subclasses, members);

        return new Element.Annotation(visibility,
                                      name,
                                      MODIFIERS.get(Keyword.STRICTFP),
                                      members, annotations,
                                      subclasses);
    }

    default void handleAnnotationBody(ArrayList<Element> subclasses, ArrayList<AnnotationMember> members) {
        handleMembers(subclasses, members,
                     false, true, false);
    }

    Element handleElement(Annotations annotations);
}
