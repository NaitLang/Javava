package pl.olafcio.javava.parser.token.annotation;

import pl.olafcio.javava.parser.token.TypeName;
import pl.olafcio.javava.parser.token.annotation.constant._Constant;

public class Annotation implements _Constant {
    private final TypeName value;
    private final AnnotationArgs arguments;

    public Annotation(TypeName value, AnnotationArgs arguments) {
        this.value = value;
        this.arguments = arguments;
    }

    public TypeName getValue() {
        return value;
    }

    public AnnotationArgs getArguments() {
        return arguments;
    }
}
