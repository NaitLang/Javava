package pl.olafcio.javava.parser.parts.keyword;

import org.jetbrains.annotations.NotNullByDefault;
import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.annotation.PXAnnotations;
import pl.olafcio.javava.parser.token.annotation.Annotations;

import java.util.HashMap;

@NotNullByDefault
public interface PXKeyword extends IParser, PXAnnotations {
    public class Modifiers extends HashMap<LexerToken, Boolean> {
        public Modifiers(Keyword... keywords) {
            for (var kw : keywords) {
                if (kw.getSoft().ordinal() <= Soft.METHOD_ONLY.ordinal()) {
                    put(new LexerToken.SoftKeyword(kw), false);
                } else {
                    put(new LexerToken.Keyword(kw), false);
                }
            }
        }

        public boolean get(Keyword keyword) {
            for (var entry : entrySet()) {
                var entrykw = entry.getKey() instanceof LexerToken.Keyword kw ? kw.value() :
                                         ((LexerToken.SoftKeyword) entry.getKey()).value();

                if (entrykw == keyword)
                    return entry.getValue();
            }

            throw new UnsupportedOperationException("'%s' not present in map".formatted(keyword));
        }
    }

    default void collectKeywords(Modifiers map) {
        for (var entry : map.entrySet())
            entry.setValue(false);

        loop:
        while (true) {
            for (var entry : map.entrySet()) {
                if (now(entry.getKey())) {
                    if (entry.getValue()) {
                        addError("Repeated modifier '%s'".formatted(entry.getKey()));
                    }

                    entry.setValue(true);

                    continue loop;
                }
            }

            return;
        }
    }

    default void collectKeywords(Modifiers map, Annotations annotations) {
        for (var entry : map.entrySet())
            entry.setValue(false);

        loop:
        while (true) {
            appendAnnotations(annotations.getAnnotations());

            for (var entry : map.entrySet()) {
                if (now(entry.getKey())) {
                    if (entry.getValue()) {
                        addError("Repeated modifier '%s'".formatted(entry.getKey()));
                    }

                    entry.setValue(true);

                    continue loop;
                }
            }

            return;
        }
    }
}
