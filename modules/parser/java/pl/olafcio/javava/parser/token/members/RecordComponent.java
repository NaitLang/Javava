package pl.olafcio.javava.parser.token.members;

import pl.olafcio.javava.parser.token.Type;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.member.RecordMember;

public class RecordComponent implements RecordMember {
    private final String name;
    private final Type type;
    private final Annotations annotations;

    public RecordComponent(String name, Type type, Annotations annotations) {
        this.name = name;
        this.type = type;
        this.annotations = annotations;
    }

    public String getName() {
        return name;
    }

    public Type getType() {
        return type;
    }

    public Annotations getAnnotations() {
        return annotations;
    }
}
