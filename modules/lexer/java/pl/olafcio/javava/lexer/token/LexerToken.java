package pl.olafcio.javava.lexer.token;

public sealed interface LexerToken permits LexerToken.Character, LexerToken.Double, LexerToken.Float, LexerToken.Int, LexerToken.Keyword, LexerToken.Literal, LexerToken.Long, LexerToken.Operator, LexerToken.SoftKeyword, LexerToken.String {
    public record String(java.lang.String value) implements LexerToken {}
    public record Literal(java.lang.String value) implements LexerToken {}
    public interface AnyKeyword {
        pl.olafcio.javava.lexer.token.Keyword value();
    }
    public record Keyword(pl.olafcio.javava.lexer.token.Keyword value) implements LexerToken, AnyKeyword {}
    public record SoftKeyword(pl.olafcio.javava.lexer.token.Keyword value) implements LexerToken, AnyKeyword {}
    public record Character(char value) implements LexerToken {}
    public record Int(int value) implements LexerToken {}
    public record Float(float value) implements LexerToken {}
    public record Double(double value) implements LexerToken {}
    public record Long(long value) implements LexerToken {}
    public record Operator(Op value) implements LexerToken {}
}
