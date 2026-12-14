package pl.olafcio.javava.compiler;

import pl.olafcio.javava.parser.document.Document;

/**
 * A compiler interface.
 * Used for partialness.
 */
public interface ICompiler {
    /**
     * Returns the parsed document.
     */
    Document parsed();

    /**
     * Returns the <i>compiler's space.</i> With it, you can access other classes.
     */
    Space space();
}
