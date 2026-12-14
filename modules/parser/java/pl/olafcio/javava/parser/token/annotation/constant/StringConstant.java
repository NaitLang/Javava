package pl.olafcio.javava.parser.token.annotation.constant;

public class StringConstant implements _Constant {
    private final String value;

    public StringConstant(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
