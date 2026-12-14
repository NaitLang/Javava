package pl.olafcio.javava.parser.token.annotation.constant;

import java.util.List;

public class ArrayConstant implements _Constant {
    private final List<_Constant> value;

    public ArrayConstant(List<_Constant> value) {
        this.value = value;
    }

    public List<_Constant> getValue() {
        return value;
    }
}
