package pl.olafcio.javava.parser.token.annotation.constant;

public class IntConstant implements _Constant {
    private final int value;

    public IntConstant(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
