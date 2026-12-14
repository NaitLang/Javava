package pl.olafcio.javava.parser.token.members;

import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.member.EnumMember;
import pl.olafcio.javava.parser.token.statement.Body;

import java.util.Optional;

public class EnumConstant implements EnumMember {
    private final String name;
    private final Optional<Body> value;
    private final Annotations annotations;

    public EnumConstant(String name, Optional<Body> value, Annotations annotations) {
        this.name = name;
        this.value = value;
        this.annotations = annotations;
    }

    public String getName() {
        return name;
    }

    public Optional<Body> getValue() {
        return value;
    }

    public Annotations getAnnotations() {
        return annotations;
    }
}
