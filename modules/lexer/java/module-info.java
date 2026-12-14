module pl.olafcio.javava.lexer {
    requires pl.olafcio.javava.error;
    requires org.apache.commons.lang3;
    requires org.jetbrains.annotations;
    exports pl.olafcio.javava.lexer;
    exports pl.olafcio.javava.lexer.token;
    exports pl.olafcio.javava.lexer.types;
    opens pl.olafcio.javava.lexer;
    opens pl.olafcio.javava.lexer.token;
    opens pl.olafcio.javava.lexer.types;
}