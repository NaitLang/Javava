package pl.olafcio.javava.parser.token.members;

import pl.olafcio.javava.parser.token.Type;
import pl.olafcio.javava.parser.token.Visibility;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.member.ClassMember;
import pl.olafcio.javava.parser.token.member.EnumMember;
import pl.olafcio.javava.parser.token.member.InterfaceMember;
import pl.olafcio.javava.parser.token.member.RecordMember;
import pl.olafcio.javava.parser.token.parameters.argument.Arguments;
import pl.olafcio.javava.parser.token.parameters.generic.Generics;
import pl.olafcio.javava.parser.token.statement.Body;

public class Method implements ClassMember, EnumMember, InterfaceMember, RecordMember {
    private final String name;
    private final boolean _synchronized;
    private final boolean _static;
    private final boolean _final;
    private final boolean _strictfp;
    private final boolean _abstract;
    private final boolean _native;
    private final Type returns;
    private final Arguments args;
    private final Generics generics;
    private final Body body;
    private final Visibility visibility;
    private final Annotations annotations;

    public Method(String name, boolean aSynchronized, boolean aStatic, boolean aFinal, boolean aStrictfp, boolean anAbstract, boolean aNative, Type returns, Arguments args, Generics generics, Body body, Visibility visibility, Annotations annotations) {
        this.name = name;
        _synchronized = aSynchronized;
        _static = aStatic;
        _final = aFinal;
        _strictfp = aStrictfp;
        _abstract = anAbstract;
        _native = aNative;
        this.returns = returns;
        this.args = args;
        this.generics = generics;
        this.body = body;
        this.visibility = visibility;
        this.annotations = annotations;
    }

    public String getName() {
        return name;
    }

    public boolean is_synchronized() {
        return _synchronized;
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

    public boolean is_abstract() {
        return _abstract;
    }

    public boolean is_native() {
        return _native;
    }

    public Type getReturns() {
        return returns;
    }

    public Arguments getArgs() {
        return args;
    }

    public Generics getGenerics() {
        return generics;
    }

    public Body getBody() {
        return body;
    }

    public Visibility getVisibility() {
        return visibility;
    }

    public Annotations getAnnotations() {
        return annotations;
    }
}
