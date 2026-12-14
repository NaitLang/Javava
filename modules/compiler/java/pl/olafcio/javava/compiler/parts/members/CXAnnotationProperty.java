package pl.olafcio.javava.compiler.parts.members;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.TypeReference;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeAnnotationNode;
import pl.olafcio.javava.compiler.ICompiler;
import pl.olafcio.javava.compiler.parts.CXDescriptor;
import pl.olafcio.javava.compiler.parts.CXTypeUse;
import pl.olafcio.javava.parser.token.members.AnnotationProperty;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.ArrayList;
import java.util.List;

public interface CXAnnotationProperty extends ICompiler, CXDescriptor, CXTypeUse {
    default void compileAnnotationProperty(ClassNode node, AnnotationProperty property) {
        var invisible = new ArrayList<TypeAnnotationNode>();
        var visible = new ArrayList<TypeAnnotationNode>();

        node.methods.add(new MethodNode(
                Opcodes.ASM9,
                Opcodes.ACC_PUBLIC | Opcodes.ACC_ABSTRACT,
                property.getName(),
                "()" + compileAnnotationPropertyType(property, invisible, visible),
                null,
                null
        ) {{
            invisibleTypeAnnotations = invisible;
            visibleTypeAnnotations = visible;

            doAnnotations(property.getAnnotations(),
                          invisibleAnnotations = new ArrayList<>(),
                          visibleAnnotations = new ArrayList<>());
        }});
    }

    default String compileAnnotationPropertyType(AnnotationProperty method, List<TypeAnnotationNode> invisible, List<TypeAnnotationNode> visible) {
        return compileTypeUse((TypeUse) method.getType(), TypeReference.METHOD_RETURN, null, invisible, visible);
    }
}
