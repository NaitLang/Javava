package pl.olafcio.javava.parser.token.parameters.argument;

import pl.olafcio.javava.parser.token.Type;
import pl.olafcio.javava.parser.token.annotation.Annotations;

public class Argument {
    private final String name;
    private final Type type;
    private final Annotations annotations;

    public Argument(String name, Type type, Annotations annotations) {
        this.name = name;
        this.type = type;
        this.annotations = annotations;
    }

    public String name() {
        return name;
    }

    public Type type() {
        return type;
    }

    public Annotations annotations() {
        return annotations;
    }
}
