package pl.olafcio.javava.parser.token.annotation.constant;

public class ShortConstant implements _Constant {
    private final short value;

    public ShortConstant(short value) {
        this.value = value;
    }

    public short getValue() {
        return value;
    }
}
