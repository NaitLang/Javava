package pl.olafcio.javava.compiler.parts;

import org.jetbrains.annotations.NotNullByDefault;
import pl.olafcio.javava.compiler.ICompiler;
import pl.olafcio.javava.parser.token.TypeName;
import pl.olafcio.javava.parser.token.type.ArrayType;
import pl.olafcio.javava.parser.token.type.PrimitiveType;
import pl.olafcio.javava.parser.token.type.UniqueType;

import java.util.HashMap;

@NotNullByDefault
public interface CXDescriptor extends ICompiler {
    static final HashMap<PrimitiveType, String> primitives
           = new HashMap<>() {{
                    put(PrimitiveType.BYTE, "B");
                    put(PrimitiveType.CHAR, "C");
                    put(PrimitiveType.DOUBLE, "D");
                    put(PrimitiveType.FLOAT, "F");
                    put(PrimitiveType.INT, "I");
                    put(PrimitiveType.LONG, "J");
                    put(PrimitiveType.SHORT, "S");
                    put(PrimitiveType.BOOLEAN, "Z");
                    put(PrimitiveType.VOID, "V");
             }};

    default String compileDescriptor(TypeName typename) {
        return switch (typename) {
            case UniqueType uniq -> "L" + space().request(typename).name + ";";
            case ArrayType array -> "[" + compileDescriptor(array.getElement());
            case PrimitiveType primitive -> primitives.get(primitive);
            default ->
                    throw new UnsupportedOperationException("[Missing Override] How to compile descriptor '%s'".formatted(typename));
        };
    }
}
