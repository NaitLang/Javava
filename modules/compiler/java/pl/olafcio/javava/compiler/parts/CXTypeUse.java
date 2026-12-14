package pl.olafcio.javava.compiler.parts;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.TypePath;
import org.objectweb.asm.tree.TypeAnnotationNode;
import pl.olafcio.javava.compiler.ICompiler;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.List;

public interface CXTypeUse extends ICompiler, CXAnnotations, CXDescriptor {
    default String compileTypeUse(TypeUse typeuse, int typeref, TypePath typepath,
                                  List<TypeAnnotationNode> invisible, List<TypeAnnotationNode> visible)
    {
        doAnnotations(
                typeuse.getAnnotations(),

                ann -> invisible.add(
                        new TypeAnnotationNode(
                                Opcodes.ASM9,
                                typeref,
                                typepath,
                                ann.desc
                        ) {{
                            values = ann.values;
                        }}
                ),

                ann -> visible.add(
                        new TypeAnnotationNode(
                                Opcodes.ASM9,
                                typeref,
                                typepath,
                                ann.desc
                        ) {{
                            values = ann.values;
                        }}
                )
        );

        return compileDescriptor(typeuse.getValue());
    }
}
