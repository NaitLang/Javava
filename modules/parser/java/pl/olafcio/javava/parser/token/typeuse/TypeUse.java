package pl.olafcio.javava.parser.token.typeuse;

import pl.olafcio.javava.parser.token.Type;
import pl.olafcio.javava.parser.token.TypeName;
import pl.olafcio.javava.parser.token.annotation.Annotations;

import java.util.List;

public class TypeUse implements Type {
    private final TypeName value;
    private final List<GenericTypeUse> generics;
    private final Annotations annotations;

    public TypeUse(TypeName value, List<GenericTypeUse> generics, Annotations annotations) {
        this.value = value;
        this.generics = generics;
        this.annotations = annotations;
    }

    public TypeName getValue() {
        return value;
    }

    public List<GenericTypeUse> getGenerics() {
        return generics;
    }

    public Annotations getAnnotations() {
        return annotations;
    }
}
