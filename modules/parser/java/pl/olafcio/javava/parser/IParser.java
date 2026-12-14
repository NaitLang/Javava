package pl.olafcio.javava.parser;

import pl.olafcio.javava.error.IRuntimeErrorContainer;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Soft;

import java.util.function.Predicate;

public interface IParser extends IRuntimeErrorContainer {
    LexerToken consume();

    <T extends LexerToken> T consume(Class<T> type);

    String consumeSoft();

    String consumeSoft(Soft minimum);

    boolean now(LexerToken... token);

    void require(LexerToken token);

    LexerToken peek(int offset);

    LexerToken peek();

    boolean reachedEOF();

    boolean reachedEOF(int offset);

    void next();

    boolean willEncounter(LexerToken token, Predicate<LexerToken> _continue);
    boolean willEncounter(Predicate<LexerToken> _continue, LexerToken... tokens);
}
