package pl.olafcio.javava.parser.parts;

import org.jetbrains.annotations.Nullable;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.annotation.PXAnnotations;
import pl.olafcio.javava.parser.parts.element.PXAnnotation;
import pl.olafcio.javava.parser.parts.element.PXClass;
import pl.olafcio.javava.parser.parts.element.PXEnum;
import pl.olafcio.javava.parser.parts.element.PXRecord;
import pl.olafcio.javava.parser.token.Element;
import pl.olafcio.javava.parser.token.annotation.Annotations;

public interface PXElements extends IParser, PXAnnotations, PXClass, PXEnum, PXAnnotation, PXRecord {
    default Element handleRootElement(Annotations annotations) {
        return handleElementGracefully(annotations);
    }

    @Nullable
    default Element handleElement() {
        return handleElementGracefully(new Annotations());
    }

    @Nullable
    default Element handleElementGracefully(Annotations annotations) {
        var element = handleElement(annotations);

        if (element == null)
            if (!annotations.getAnnotations().isEmpty())
                addError("Trailing annotations");

        return element;
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Nullable
    default Element handleElement(Annotations annotations) {
        Element output;

             if ((output = handleClass(annotations)) != null);
        else if ((output = handleEnum(annotations)) != null);
        else if ((output = handleAnnotation(annotations)) != null);
        else if ((output = handleRecord(annotations)) != null);
        else
            return null;

        return output;
    }

    default RuntimeException createExpectedElementError(LexerToken initialToken) {
        return constructError("Expected class/interface/enum/@interface/record, got %s".formatted(initialToken == null ? "EOF" : "'" + initialToken + "'"));
    }
}
