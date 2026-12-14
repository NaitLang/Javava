package pl.olafcio.javava.parser.parts;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Op;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.annotation.PXAnnotations;
import pl.olafcio.javava.parser.token.TypeName;
import pl.olafcio.javava.parser.token.type.ArrayType;
import pl.olafcio.javava.parser.token.typeuse.GenericTypeUse;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.ArrayList;
import java.util.function.Supplier;

public interface PXTypeUse extends IParser, PXTypeName, PXAnnotations {
    /**
     * Handles type uses.
     * <br/><br/>
     * <h3>Examples</h3>
     * <p>
     *     <ul>
     *         <li>{@linkplain pl.olafcio.javava.parser.token.type.UniqueType <code color="#a0901e">String</code>}</li>
     *         <li>{@linkplain pl.olafcio.javava.parser.token.type.PrimitiveType#INT <code color="#a0907e">int</code>}{@linkplain pl.olafcio.javava.parser.token.type.ArrayType <code color="#666666">[]</code>}</li>
     *         <li>{@linkplain pl.olafcio.javava.parser.token.type.UniqueType <code color="#a0901e">Processor</code>}{@linkplain TypeUse#getGenerics() <code color="#666666">&lt;</code>}{@linkplain pl.olafcio.javava.parser.token.type.UniqueType <code color="#807000">LexerToken</code>}{@linkplain TypeUse#getGenerics() <code color="#666666">&gt;</code>}</li>
     *         <li>{@linkplain pl.olafcio.javava.parser.token.annotation.Annotations <code color="#ff901e">@Cleanup</code>}<code> </code>{@linkplain pl.olafcio.javava.parser.token.type.UniqueType <code color="#c0b09e">Float</code>}</li>
     *     </ul>
     *     <br/>
     * <h3>Explanation</h3>
     * <p>
     * A type use is made of 3 parts:
     * <ul>
     *     <li>annotations <i color="#444">({@linkplain TypeUse#getAnnotations() Field} / {@linkplain pl.olafcio.javava.parser.token.annotation.Annotations Class});</i></li>
     *     <li>type &emsp;&emsp;&emsp; <i color="#444">({@linkplain TypeUse#getValue() Field} / {@linkplain pl.olafcio.javava.parser.token.TypeName Class});</i></li>
     *     <li>generics &emsp; <i color="#444">({@linkplain TypeUse#getGenerics() Field} / {@linkplain pl.olafcio.javava.parser.token.parameters.generic.Generics Class}).</i></li>
     * </ul>
     * <p>
     * Typenames, also referred to as types, don't have information about annotations or generics themselves.<p>
     * However, typenames store information like if the type is an array.
     */
    default TypeUse handleTypeUse() {
        return handleTypeUse(this::handleTypeName);
    }

    default TypeUse handleTypeUse(Supplier<TypeName> typeNameHandler) {
        var typeAnnotations = handleAnnotations();
        var typeName = typeNameHandler.get();
        var typeGenerics = handleUseGenerics();

        return new TypeUse(
                typeName,
                typeGenerics,
                typeAnnotations
        );
    }

    /**
     * Handles C-style array declarations.
     * <br/><br/>
     * <h3>Examples</h3>
     * <p>
     *     <ul>
     *         <li>{@code private static final String userIDs}<b color="#ff901e">{@code []}</b>{@code ;}</li>
     *         <li>{@code private static final String getNicks()}<b color="#ff901e">{@code []}</b><code> { ... }</code></li>
     *     </ul>
     */
    default TypeUse handleTypeUsePostfix(TypeUse value) {
        if (now(new LexerToken.Operator(Op.LSQUARE))) {
            require(new LexerToken.Operator(Op.RSQUARE));
            return new TypeUse(new ArrayType(value.getValue()), value.getGenerics(), value.getAnnotations());
        }

        return value;
    }

    /**
     * Handles generic usage.
     * <br/><br/>
     * <h3>Examples</h3>
     * <p>
     *     <ul>
     *         <li>{@code <LexerToken>}</li>
     *         <li>{@code <>}</li>
     *         <li>{@code <?>}</li>
     *         <li>{@code <String, ?>}</li>
     *     </ul>
     */
    default ArrayList<GenericTypeUse> handleUseGenerics() {
        if (now(new LexerToken.Operator(Op.LANGLE))) {
            var map = new ArrayList<GenericTypeUse>();

            while (!now(new LexerToken.Operator(Op.RANGLE))) {
                map.add(handleUseGeneric(true));
            }

            return map;
        } else {
            return null;
        }
    }

    default GenericTypeUse handleUseGeneric(boolean allowAny) {
        if (now(new LexerToken.Operator(Op.QUESTION))) {
            if (now(new LexerToken.Keyword(Keyword.EXTENDS)))
                return new GenericTypeUse.WildcardExtends(handleTypeUse());
            else if (now(new LexerToken.Keyword(Keyword.SUPER)))
                return new GenericTypeUse.WildcardSuper(handleTypeUse());
            else if (allowAny)
                return new GenericTypeUse.Wildcard();

            return handleUseGenericWildcardNotAllowed();
        }

        return new GenericTypeUse.Concrete(handleTypeUse());
    }

    /**
     * Called when {@link #handleUseGeneric(boolean) handleUseGeneric(false)} is called and encounters {@code <?>}.
     */
    default GenericTypeUse handleUseGenericWildcardNotAllowed() {
        throw constructError("Pure wildcard not allowed here (an 'extends' or 'super' bound is required)");
    }
}
