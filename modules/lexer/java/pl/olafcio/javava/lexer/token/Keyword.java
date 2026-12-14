package pl.olafcio.javava.lexer.token;

import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.LinkedHashMap;

public enum Keyword {
    CLASS(true),
    ENUM(true),
    INTERFACE(true),
    RECORD(true),
    ABSTRACT(true),
    SEALED(true),
    NON_SEALED(Soft.NEVER),
    FINAL(true),
    PACKAGE(true),
    IMPORT(true),
    PUBLIC(Soft.METHOD_AND_FIELD),
    PROTECTED(Soft.METHOD_AND_FIELD),
    PRIVATE(Soft.METHOD_AND_FIELD),
    SWITCH(true),
    DEFAULT(true),
    CASE(true),
    IF(Soft.METHOD_ONLY),
    ELSE(true),
    ASSERT(Soft.METHOD_ONLY),
    DO(Soft.METHOD_ONLY),
    WHILE(Soft.METHOD_ONLY),
    FOR(Soft.METHOD_ONLY),
    BOOLEAN,
    BYTE,
    CHAR,
    DOUBLE,
    INT,
    FLOAT,
    LONG,
    SHORT,
    NEW(true),
    RETURN(true),
    YIELD(true),
    PERMITS(true),
    IMPLEMENTS(true),
    EXTENDS(true),
    SUPER(true),
    SYNCHRONIZED(true),
    TRANSIENT(true),
    VOLATILE(true),
    THIS(Soft.METHOD_ONLY),
    STATIC(true),
    VOID(Soft.METHOD_ONLY),
    THROW(true),
    THROWS(true),
    TRY(true),
    CATCH(true),
    FINALLY(true),
    VAR(true),
    NULL(Soft.METHOD_ONLY),
    TRUE(Soft.METHOD_ONLY),
    FALSE(Soft.METHOD_ONLY),
    STRICTFP(true),
    NATIVE(true),
    BREAK(true),
    CONTINUE(true),
    INSTANCEOF(Soft.METHOD_ONLY),
    MODULE(true),
    EXPORTS(true),
    OPENS(true),
    USES(true),
    PROVIDES(true),
    REQUIRES(true),
    CONST(true),
    GOTO(true),
    UNDERSCORE(Soft.NEVER) {
        @Override
        public String getCodeName() {
            return "_";
        }
    };

    private final String codename;
    private Soft soft = Soft.NO;

    Keyword() {
        codename = name().toLowerCase().replace("_", "-");
    }

    Keyword(boolean soft) {
        this();
        this.soft = soft ? Soft.YES : Soft.NO;
    }

    Keyword(Soft soft) {
        this();
        this.soft = soft;
    }

    public String getCodeName() {
        return codename;
    }

    public Soft getSoft() {
        return soft;
    }

    private static final LinkedHashMap<String, Keyword> map
                   = new LinkedHashMap<>();

    static {
        var vals = values();

        Arrays.parallelSort(vals, (c1, c2) -> c2.getCodeName().length() - c1.getCodeName().length());

        for (var val : values())
            map.put(val.getCodeName(), val);
    }

    @Nullable
    public static Keyword from(String codename) {
        return map.get(codename);
    }
}
