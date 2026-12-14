package pl.olafcio.javava.lexer.token;

public enum Op {
    COLON(':'),
    SEMICOLON(';'),
    EQUALS("=="),
    NOT_EQUAL("!="),
    LESS_OR_EQUAL("<="),
    GREATER_OR_EQUAL(">="),
    ARROW("->"),
    LSHIFT_SET("<<="),
    RSHIFT_SET(">>="),
    RSHIFT(">>"),
    LSHIFT("<<"),
    LCURLY('{'),
    RCURLY('}'),
    LPAREN('('),
    RPAREN(')'),
    LSQUARE('['),
    RSQUARE(']'),
    LANGLE('<'),
    RANGLE('>'),
    DOT('.'),
    COMMA(','),
    AT('@'),
    SET('='),
    PLUS('+'),
    MINUS('-'),
    SLASH('/'),
    STAR('*'),
    TILDE('~'),
    PERCENT('%'),
    QUESTION('?'),
    AMPERSAND('&'),
    VLINE('|'),
    INCREMENT("++"),
    DECREMENT("--"),
    PLUS_SET("+="),
    MINUS_SET("-="),
    STAR_SET("*="),
    SLASH_SET("/="),
    VLINE_SET("|="),
    AMPERSAND_SET("&="),
    AND("&&"),
    OR("||");

    //TODO More math

    Op(char ch) {
        this(String.valueOf(ch));
    }

    private final String value;

    Op(String value) {
        this.value = value;
    }

    public String getCodeValue() {
        return value;
    }
}
