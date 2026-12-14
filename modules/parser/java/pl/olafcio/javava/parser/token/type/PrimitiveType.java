package pl.olafcio.javava.parser.token.type;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.parser.token.TypeName;

public enum PrimitiveType implements TypeName {
    FLOAT(Keyword.FLOAT),
    DOUBLE(Keyword.DOUBLE),
    LONG(Keyword.LONG),
    SHORT(Keyword.SHORT),
    INT(Keyword.INT),
    CHAR(Keyword.CHAR),
    BYTE(Keyword.BYTE),
    BOOLEAN(Keyword.BOOLEAN),
    VOID(Keyword.VOID);

    private final Keyword keyword;

    PrimitiveType(Keyword keyword) {
        this.keyword = keyword;
    }

    public Keyword getKeyword() {
        return keyword;
    }
}
