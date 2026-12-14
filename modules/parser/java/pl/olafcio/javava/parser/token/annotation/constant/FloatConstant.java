package pl.olafcio.javava.parser.token.annotation.constant;

public class FloatConstant implements _Constant {
    private final float value;

    public FloatConstant(float value) {
        this.value = value;
    }

    public float getValue() {
        return value;
    }
}
