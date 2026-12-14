package pl.olafcio.javava.compiler.parts.members;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import pl.olafcio.javava.compiler.ICompiler;
import pl.olafcio.javava.compiler.parts.CXDescriptor;
import pl.olafcio.javava.compiler.parts.CXTypeUse;
import pl.olafcio.javava.parser.token.members.EnumConstant;

import java.util.ArrayList;

public interface CXEnumConstant extends ICompiler, CXDescriptor, CXTypeUse {
    default void compileEnumConstant(ClassNode node, EnumConstant field) {
//        var invisible = new ArrayList<TypeAnnotationNode>();
//        var visible = new ArrayList<TypeAnnotationNode>();

        node.fields.add(new FieldNode(
                Opcodes.ASM9,
                Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL | Opcodes.ACC_ENUM,
                field.getName(),
                node.name,
                null,
                null
        ) {{
//            invisibleTypeAnnotations = invisible;
//            visibleTypeAnnotations = visible;

            doAnnotations(field.getAnnotations(),
                          invisibleAnnotations = new ArrayList<>(),
                          visibleAnnotations = new ArrayList<>());
        }});
    }
}
