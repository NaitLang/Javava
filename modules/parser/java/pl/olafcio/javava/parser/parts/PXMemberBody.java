package pl.olafcio.javava.parser.parts;

import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.annotation.PXAnnotations;
import pl.olafcio.javava.parser.parts.member.PXAnnotationProperty;
import pl.olafcio.javava.parser.parts.member.PXField;
import pl.olafcio.javava.parser.parts.member.PXMethod;
import pl.olafcio.javava.parser.token.Element;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.member._Member;

import java.util.ArrayList;

public interface PXMemberBody extends IParser, PXAnnotations, PXPremature, PXMethod, PXAnnotationProperty, PXField {
    Element handleElement(Annotations annotations);

    @SuppressWarnings("unchecked")
    default <T extends _Member> void handleMembers(ArrayList<Element> subclasses, ArrayList<T> members,
                                                   boolean allowMethods, boolean allowAnnotationProperties, boolean allowFields)
    {
        while (!now(new LexerToken.Operator(Op.RCURLY))) {
            var memberAnnotations = handleAnnotations();

            var element = handleElement(memberAnnotations);
            if (element != null) {
                subclasses.add(element);
                continue;
            }

            var member = handlePrematureMember(memberAnnotations);

            if (allowMethods) {
                var method = handleMethod(member);
                if (method != null) {
                    members.add((T) method);
                    continue;
                }
            }

            if (allowAnnotationProperties) {
                var property = handleAnnotationProperty(member);
                if (property != null) {
                    members.add((T) property);
                    continue;
                }
            }

            if (allowFields) {
                var field = handleField(member);
                if (field != null) {
                    members.add((T) field);
                    continue;
                }
            }

            addError("Unexpected '%s'".formatted(peek()));
        }
    }
}
