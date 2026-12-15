package pl.olafcio.javava.compiler.parts.members;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.TypeReference;
import org.objectweb.asm.tree.*;
import pl.olafcio.javava.compiler.ICompiler;
import pl.olafcio.javava.compiler.parts.CXDescriptor;
import pl.olafcio.javava.compiler.parts.util.CXPrimitiveJVM;
import pl.olafcio.javava.compiler.parts.CXTypeUse;
import pl.olafcio.javava.parser.token.members.RecordComponent;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.ArrayList;
import java.util.List;

public interface CXRecordComponent extends ICompiler, CXDescriptor, CXTypeUse, CXPrimitiveJVM {
    default void compileRecordComponent(ClassNode node, RecordComponent component) {
        var invisible = new ArrayList<TypeAnnotationNode>();
        var visible = new ArrayList<TypeAnnotationNode>();

        var descriptor = compileDescriptor(((TypeUse) component.getType()).getValue());

        // All this bullshit for a stupid record component.
        node.methods.add(new MethodNode(
                Opcodes.ASM9,
                Opcodes.ACC_PUBLIC | Opcodes.ACC_SYNTHETIC,
                component.getName(),
                "()" + compileRecordComponentType(component, invisible, visible),
                null,
                null
        ) {{
            invisibleTypeAnnotations = invisible;
            visibleTypeAnnotations = visible;

            doAnnotations(component.getAnnotations(),
                          invisibleAnnotations = new ArrayList<>(),
                          visibleAnnotations = new ArrayList<>());

            maxLocals = 1;
            maxStack = 1;

            instructions = new InsnList() {{
                add(new VarInsnNode(Opcodes.ALOAD, 0));
                add(new FieldInsnNode(Opcodes.GETFIELD, node.name, component.getName(), descriptor));
                add(new InsnNode(returnOf(descriptor)));
            }};
        }});

        if (node.recordComponents == null)
            node.recordComponents = new ArrayList<>();

        node.recordComponents.add(new RecordComponentNode(
                Opcodes.ASM9,
                component.getName(),
                descriptor,
                null
        ));

        node.fields.add(new FieldNode(
                Opcodes.ASM9,
                Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL,
                component.getName(),
                descriptor,
                null,
                null
        ));
    }

    default String compileRecordComponentType(RecordComponent method, List<TypeAnnotationNode> invisible, List<TypeAnnotationNode> visible) {
        return compileTypeUse((TypeUse) method.getType(), TypeReference.METHOD_RETURN, null, invisible, visible);
    }
}
