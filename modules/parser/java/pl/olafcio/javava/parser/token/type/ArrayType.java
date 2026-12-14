package pl.olafcio.javava.parser.token.type;

import pl.olafcio.javava.parser.token.TypeName;

import java.util.Objects;

public class ArrayType implements TypeName {
    private final TypeName element;

    public ArrayType(TypeName element) {
        this.element = element;
    }

    public TypeName getElement() {
        return element;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ArrayType) obj;
        return Objects.equals(this.element, that.element);
    }

    @Override
    public int hashCode() {
        return Objects.hash(element);
    }

    @Override
    public String toString() {
        return "ArrayType[" +
                "element=" + element + ']';
    }
}
