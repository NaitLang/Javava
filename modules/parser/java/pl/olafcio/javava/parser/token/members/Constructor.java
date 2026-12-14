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

public class Constructor implements ClassMember, EnumMember, InterfaceMember, RecordMember {
    private final Type returns;
    private final Arguments args;
    private final Generics generics;
    private final Body body;
    private final Visibility visibility;
    private final Annotations annotations;

    public Constructor(Type returns, Arguments args, Generics generics, Body body, Visibility visibility, Annotations annotations) {
        this.returns = returns;
        this.args = args;
        this.generics = generics;
        this.body = body;
        this.visibility = visibility;
        this.annotations = annotations;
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
