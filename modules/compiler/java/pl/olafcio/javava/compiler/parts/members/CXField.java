package pl.olafcio.javava.compiler.parts.members;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.TypeReference;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.TypeAnnotationNode;
import pl.olafcio.javava.compiler.ICompiler;
import pl.olafcio.javava.compiler.parts.CXDescriptor;
import pl.olafcio.javava.compiler.parts.CXTypeUse;
import pl.olafcio.javava.parser.token.members.Field;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.ArrayList;
import java.util.List;

public interface CXField extends ICompiler, CXDescriptor, CXTypeUse {
    default void compileField(ClassNode node, Field field) {
        var invisible = new ArrayList<TypeAnnotationNode>();
        var visible = new ArrayList<TypeAnnotationNode>();

        node.fields.add(new FieldNode(
                Opcodes.ASM9,
                Opcodes.ACC_PUBLIC,
                field.getName(),
                compileFieldType(field, invisible, visible),
                null,
                null
        ) {{
            invisibleTypeAnnotations = invisible;
            visibleTypeAnnotations = visible;

            doAnnotations(field.getAnnotations(),
                          invisibleAnnotations = new ArrayList<>(),
                          visibleAnnotations = new ArrayList<>());
        }});
    }

    default String compileFieldType(Field field, List<TypeAnnotationNode> invisible, List<TypeAnnotationNode> visible) {
        return compileTypeUse((TypeUse) field.getType(), TypeReference.FIELD, null, invisible, visible);
    }
}
