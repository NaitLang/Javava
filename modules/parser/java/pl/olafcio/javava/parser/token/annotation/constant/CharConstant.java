package pl.olafcio.javava.parser.token.annotation.constant;

public class CharConstant implements _Constant {
    private final char value;

    public CharConstant(char value) {
        this.value = value;
    }

    public char getValue() {
        return value;
    }
}
