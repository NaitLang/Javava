package pl.olafcio.javava.parser.token.members;

import pl.olafcio.javava.parser.token.Type;
import pl.olafcio.javava.parser.token.Visibility;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.member.ClassMember;
import pl.olafcio.javava.parser.token.member.EnumMember;
import pl.olafcio.javava.parser.token.member.RecordMember;
import pl.olafcio.javava.parser.token.statement.Body;

import java.util.Optional;

public class Field implements ClassMember, EnumMember, RecordMember {
    private final String name;
    private final boolean _static;
    private final boolean _final;
    private final boolean _strictfp;
    private final boolean _volatile;
    private final boolean _transient;
    private final Type type;
    private final Optional<Body> value;
    private final Visibility visibility;
    private final Annotations annotations;

    public Field(String name, boolean aStatic, boolean aFinal, boolean aStrictfp, boolean aVolatile, boolean aTransient, Type type, Optional<Body> value, Visibility visibility, Annotations annotations) {
        this.name = name;
        _static = aStatic;
        _final = aFinal;
        _strictfp = aStrictfp;
        _volatile = aVolatile;
        _transient = aTransient;
        this.type = type;
        this.value = value;
        this.visibility = visibility;
        this.annotations = annotations;
    }

    public String getName() {
        return name;
    }

    public boolean is_static() {
        return _static;
    }

    public boolean is_final() {
        return _final;
    }

    public boolean is_strictfp() {
        return _strictfp;
    }

    public boolean is_volatile() {
        return _volatile;
    }

    public boolean is_transient() {
        return _transient;
    }

    public Type getType() {
        return type;
    }

    public Optional<Body> getValue() {
        return value;
    }

    public Visibility getVisibility() {
        return visibility;
    }

    public Annotations getAnnotations() {
        return annotations;
    }
}
