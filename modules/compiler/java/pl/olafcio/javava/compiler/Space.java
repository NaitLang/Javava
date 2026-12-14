package pl.olafcio.javava.compiler;

import org.objectweb.asm.tree.ClassNode;
import pl.olafcio.javava.parser.token.TypeName;

/**
 * A class finding facility.
 */
@FunctionalInterface
public interface Space {
    ClassNode request(TypeName typeName);
}
