package pl.olafcio.javava.parser.parts.annotation;

import org.jetbrains.annotations.NotNull;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.PXTypeName;
import pl.olafcio.javava.parser.token.annotation.Annotation;
import pl.olafcio.javava.parser.token.annotation.Annotations;

import java.util.ArrayList;
import java.util.List;

public interface PXAnnotations extends IParser, PXTypeName, PXAnnotationArgs {
    default Annotations handleAnnotations() {
        var annotations = new ArrayList<Annotation>();

        appendAnnotations(annotations);

        return new Annotations(annotations);
    }

    default void appendAnnotations(List<Annotation> annotations) {
        while (peek(0).equals(new LexerToken.Operator(Op.AT)) && peek(1) instanceof LexerToken.Literal) {
            annotations.add(handleAnnotationUse());
        }
    }

    @NotNull
    default Annotation handleAnnotationUse() {
        require(new LexerToken.Operator(Op.AT));

        var name = handleTypeName();
        var args = handleAnnotationArgs();

        return new Annotation(name, args);
    }
}
