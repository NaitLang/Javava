package pl.olafcio.javava.lexer.token;

/**
 * Declares a keyword's softness.
 */
public enum Soft {
    /**
     * The keyword can be used in all literals.
     */
    YES,

    /**
     * The keyword can only be used in method, field and package names.
     */
    METHOD_AND_FIELD,

    /**
     * The keyword can only be used in method and package names.
     */
    METHOD_ONLY,

    /**
     * The keyword can only be used in subpackage names.
     */
    NO,

    /**
     * The keyword can only ever be used as a keyword.
     */
    NEVER
}
