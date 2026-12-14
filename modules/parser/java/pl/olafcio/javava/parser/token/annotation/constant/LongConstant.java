package pl.olafcio.javava.parser.token.annotation.constant;

public class LongConstant implements _Constant {
    private final long value;

    public LongConstant(long value) {
        this.value = value;
    }

    public long getValue() {
        return value;
    }
}
