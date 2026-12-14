package pl.olafcio.javava.parser.token.members;

import pl.olafcio.javava.parser.token.Type;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.annotation.constant._Constant;
import pl.olafcio.javava.parser.token.member.AnnotationMember;

import java.util.Optional;

public class AnnotationProperty implements AnnotationMember {
    private final String name;
    private final Type type;
    private final Optional<_Constant> defaultValue;
    private final Annotations annotations;

    public AnnotationProperty(String name, Type type, Optional<_Constant> defaultValue, Annotations annotations) {
        this.name = name;
        this.type = type;
        this.defaultValue = defaultValue;
        this.annotations = annotations;
    }

    public String getName() {
        return name;
    }

    public Type getType() {
        return type;
    }

    public Optional<_Constant> getDefaultValue() {
        return defaultValue;
    }

    public Annotations getAnnotations() {
        return annotations;
    }
}
