package pl.olafcio.javava.parser.token.annotation.constant;

import pl.olafcio.javava.parser.token.TypeName;

public class TypeConstant implements _Constant {
    private final TypeName typeName;

    public TypeConstant(TypeName typeName) {
        this.typeName = typeName;
    }

    public TypeName getTypeName() {
        return typeName;
    }
}
