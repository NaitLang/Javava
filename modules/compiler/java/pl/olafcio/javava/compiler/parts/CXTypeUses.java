package pl.olafcio.javava.compiler.parts;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.TypePath;
import org.objectweb.asm.tree.TypeAnnotationNode;
import pl.olafcio.javava.compiler.ICompiler;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public interface CXTypeUses extends ICompiler, CXAnnotations, CXDescriptor {
    default List<String> compileTypeUses(List<TypeUse> typeuse, int typeref, int offset,
                                         List<TypeAnnotationNode> invisible, List<TypeAnnotationNode> visible)
    {
        var list = new ArrayList<String>();
        var offsetAtom = new AtomicInteger(offset);

        for (var tu : typeuse) {
            list.add(compileDescriptor(tu.getValue()));

            doAnnotations(
                    tu.getAnnotations(),

                    ann -> invisible.add(
                            new TypeAnnotationNode(
                                    Opcodes.ASM9,
                                    typeref,
                                    TypePath.fromString(".".repeat(offsetAtom.getAndIncrement())),
                                    ann.desc
                            ) {{
                                values = ann.values;
                            }}
                    ),

                    ann -> visible.add(
                            new TypeAnnotationNode(
                                    Opcodes.ASM9,
                                    typeref,
                                    TypePath.fromString(".".repeat(offsetAtom.getAndIncrement())),
                                    ann.desc
                            ) {{
                                values = ann.values;
                            }}
                    )
            );
        }

        return list;
    }
}
