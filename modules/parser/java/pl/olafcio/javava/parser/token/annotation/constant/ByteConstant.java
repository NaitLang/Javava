package pl.olafcio.javava.parser.token.annotation.constant;

public class ByteConstant implements _Constant {
    private final byte value;

    public ByteConstant(byte value) {
        this.value = value;
    }

    public byte getValue() {
        return value;
    }
}
