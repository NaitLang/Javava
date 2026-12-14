package pl.olafcio.javava.parser;

import org.jetbrains.annotations.NotNull;
import pl.olafcio.javava.error.ErrorContainer;
import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.document.Document;
import pl.olafcio.javava.parser.document.Import;
import pl.olafcio.javava.parser.document.ImportAll;
import pl.olafcio.javava.parser.parts.PXElements;
import pl.olafcio.javava.parser.parts.PXVisibility;
import pl.olafcio.javava.parser.token.Element;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class Parser extends ErrorContainer<ParserError> implements IParser, PXElements, PXVisibility {
    // Input
    private final List<LexerToken> input;
    private final String filename;
    // Progress
    private int index = 0;

    public Parser(List<LexerToken> input, String filename) {
        this.input = input;
        this.filename = filename;
    }

    @Override
    public ParserError constructError(String message) {
        return new ParserError(message, filename);
    }

    @Override
    public final LexerToken consume() {
        return input.get(index++);
    }

    @SuppressWarnings("unchecked")
    @Override
    public final <T extends LexerToken> T consume(Class<T> type) {
        var token = consume();
        if (!type.isInstance(token)) {
            // Cannot delay error here, as the return value is used non-null-safely
            throw constructError("Expected '%s', got '%s'".formatted(type, token));
        }

        return (T) token;
    }

    @Override
    public final String consumeSoft() {
        var token = consume();
        if (token instanceof LexerToken.Literal(String value))
            return value;
        else if (token instanceof LexerToken.Keyword(Keyword kw) && kw.getSoft() != Soft.NEVER)
            return kw.getCodeName();
        else if (token instanceof LexerToken.SoftKeyword(Keyword kw))
            return kw.getCodeName();

        addError("Expected very soft literal, got '%s'".formatted(token));
        return "";
    }

    @Override
    public final String consumeSoft(Soft minimum) {
        var token = consume();
        if (token instanceof LexerToken.Literal(String value))
            return value;
        else if (token instanceof LexerToken.SoftKeyword(Keyword kw) && kw.getSoft().ordinal() <= minimum.ordinal())
            return kw.getCodeName();

//        addError("Expected soft(<= %s) literal, got '%s'".formatted(minimum.name(), token));

        addError("Expected %s literal, got '%s'".formatted(minimum == Soft.METHOD_ONLY ? "medium" : "soft", token));
        return "";
    }

    @Override
    public final boolean now(LexerToken... tokens) {
        int i = 0;
        for (var token : tokens)
            if (!peek(i++).equals(token))
                return false;

        index += i;

        return true;
    }

    @Override
    public final void require(LexerToken token) {
        if (!now(token))
            addError("Expected '%s', got '%s'".formatted(token, peek()));
    }

    @Override
    public final LexerToken peek(int offset) {
        return input.get(index + offset);
    }

    @Override
    public final LexerToken peek() {
        return input.get(index);
    }

    @Override
    public final boolean reachedEOF() {
        return index >= input.size();
    }

    @Override
    public final boolean reachedEOF(int offset) {
        return (index + offset) >= input.size();
    }

    @Override
    public final void next() {
        index++;
    }

    @Override
    public final boolean willEncounter(LexerToken token, Predicate<LexerToken> _continue) {
        int i = 0;

        while (!reachedEOF(i)) {
            var nxt = peek(i++);
            if (nxt.equals(token)) {
                return true;
            } else if (!_continue.test(nxt)) {
                return false;
            }
        }

        return false;
    }

    @Override
    public boolean willEncounter(Predicate<LexerToken> _continue, LexerToken... tokens) {
        int i = 0;
        int b = 0;

        while (!reachedEOF(i)) {
            var nxt = peek(i++);
            if (nxt.equals(tokens[b])) {
                b++;

                if (b == tokens.length)
                    return true;
            } else if (!_continue.test(nxt)) {
                return false;
            } else if (b > 0) {
                b = 0;
            }
        }

        return false;
    }

    public Document run() {
        final var pkg = getPackage();
        final var imports = getImports();

        return new Document(pkg, imports, handleElements());
    }

    protected Element handleElements() {
        var annotations = handleAnnotations();
        var initialToken = reachedEOF() ? null : peek();

        if (isValidElementVisibility(initialToken) && !reachedEOF(1))
            initialToken = peek(1);

        Element root = null;

        while (!reachedEOF()) {
            root = handleRootElement(annotations);

            if (root == null)
                addError("Unexpected token '%s'".formatted(consume()));
            else break;
        }

        if (root == null) {
            throw createExpectedElementError(initialToken);
        }

        while (!reachedEOF()) {
            var element = handleElement();
            if (element == null) {
                addError("Unexpected token '%s'".formatted(consume()));
            } else {
                addError("Unexpected %s '%s'".formatted(element.getClass().getSimpleName(), element.name()));

                root.subclasses().add(element);
            }
        }

        return root;
    }

    @NotNull
    protected ArrayList<Import> getImports() {
        var imports = new ArrayList<Import>();

        while (now(new LexerToken.SoftKeyword(Keyword.IMPORT))) {
            var value = new ArrayList<String>();
            value.add(consume(LexerToken.Literal.class).value());

            Function<String[], Import> constructor = Import::new;

            while (now(new LexerToken.Operator(Op.DOT))) {
                if (now(new LexerToken.Operator(Op.STAR))) {
                    constructor = ImportAll::new;
                    break;
                }

                value.add(consumeSoft());
            }

            require(new LexerToken.Operator(Op.SEMICOLON));

            imports.add(constructor.apply(value.toArray(String[]::new)));
        }

        return imports;
    }

    @NotNull
    protected String[] getPackage() {
        if (now(new LexerToken.SoftKeyword(Keyword.PACKAGE))) {
            // Optional, as there's the unnamed package
            var value = new ArrayList<String>();
            value.add(consume(LexerToken.Literal.class).value());

            while (now(new LexerToken.Operator(Op.DOT))) {
                value.add(consumeSoft());
            }

            require(new LexerToken.Operator(Op.SEMICOLON));

            return value.toArray(String[]::new);
        } else {
            return new String[]{};
        }
    }
}
