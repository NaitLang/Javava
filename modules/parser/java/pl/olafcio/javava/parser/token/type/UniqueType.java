package pl.olafcio.javava.parser.token.type;

import pl.olafcio.javava.parser.token.TypeName;

public class UniqueType implements TypeName {
    private final String[] name;

    public UniqueType(String[] name) {
        this.name = name;
    }

    public String[] name() {
        return name;
    }

    @Override
    public String toString() {
        return "UniqueType[" +
                "name=" + String.join(".", name) + ']';
    }
}
