package pl.olafcio.javava.parser.token.parameters.generic;

import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

public class Generic {
    private final String name;
    private final Annotations annotations;

    public Generic(String name, Annotations annotations) {
        this.name = name;
        this.annotations = annotations;
    }

    public String getName() {
        return name;
    }

    public Annotations getAnnotations() {
        return annotations;
    }

    public static class Extending extends Generic {
        private final TypeUse _extends;

        public Extending(String name, Annotations annotations, TypeUse anExtends) {
            super(name, annotations);
            _extends = anExtends;
        }

        public TypeUse get_extends() {
            return _extends;
        }
    }
}
