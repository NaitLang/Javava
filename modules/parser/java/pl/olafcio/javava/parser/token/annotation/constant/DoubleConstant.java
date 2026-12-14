package pl.olafcio.javava.parser.token.annotation.constant;

public class DoubleConstant implements _Constant {
    private final double value;

    public DoubleConstant(double value) {
        this.value = value;
    }

    public double getValue() {
        return value;
    }
}
