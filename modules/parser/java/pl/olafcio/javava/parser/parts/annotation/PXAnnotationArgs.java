package pl.olafcio.javava.parser.parts.annotation;

import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.token.annotation.AnnotationArgs;

import java.util.concurrent.atomic.AtomicBoolean;

public interface PXAnnotationArgs extends IParser, PXConstant {
    default AnnotationArgs handleAnnotationArgs() {
        var args = new AnnotationArgs();
        var positioned = new AtomicBoolean();

        if (now(new LexerToken.Operator(Op.LPAREN))) {
            while (!now(new LexerToken.Operator(Op.RPAREN))) {
                if (encounteringAnnotationArgPositional()) {
                    // Named
                    handleAnnotationArgNamed(positioned, args);
                } else {
                    // Value
                    handleAnnotationArgPositional(args, positioned);
                }
            }
        }

        return args;
    }

    default boolean encounteringAnnotationArgPositional() {
        return (peek(0) instanceof LexerToken.Literal || peek(0) instanceof LexerToken.SoftKeyword) &&
                peek(1).equals(new LexerToken.Operator(Op.SET));
    }

    default void handleAnnotationArgPositional(AnnotationArgs args, AtomicBoolean positioned) {
        if (!args.isEmpty())
            addError("Cannot mix keyword arguments with positional arguments");

        args.put("value", handleConstant());
        positioned.set(true);
    }

    default void handleAnnotationArgNamed(AtomicBoolean positioned, AnnotationArgs args) {
        if (positioned.get())
            addError("Cannot mix keyword arguments with positional arguments");

        var name = consumeSoft(Soft.METHOD_ONLY);

        next();

        if (args.containsKey(name))
            addError("Duplicated key '%s'".formatted(name));
        else
            args.put(name, handleConstant());
    }
}
