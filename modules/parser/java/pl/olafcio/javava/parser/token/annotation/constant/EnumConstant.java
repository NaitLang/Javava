package pl.olafcio.javava.parser.token.annotation.constant;

import pl.olafcio.javava.parser.token.TypeName;

public class EnumConstant implements _Constant {
    private final TypeName typeName;
    private final String element;

    public EnumConstant(TypeName typeName, String element) {
        this.typeName = typeName;
        this.element = element;
    }

    public TypeName getTypeName() {
        return typeName;
    }

    public String getElement() {
        return element;
    }
}
