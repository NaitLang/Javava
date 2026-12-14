package pl.olafcio.javava.compiler.parts.util;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import pl.olafcio.javava.compiler.ICompiler;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Lovely pojo yes yes mmm boys.
 * Shi I meant mmm pojo.
 */
public interface CXPOJO extends ICompiler, CXPrimitiveJVM, CXAutoBox {
    default void generateTupleConstructor(ClassNode node, List<RecordComponentNode> recordComponents) {
        var method = new MethodNode();

        method.name = "<init>";
        method.desc = "(" + recordComponents.stream()
                                            .map(n -> n.descriptor)
                                            .collect(Collectors.joining())
                    + ")V";

        method.access = Opcodes.ACC_PUBLIC | Opcodes.ACC_SYNTHETIC;

        if (!method.desc.equals("()V")) {
            method.maxLocals = recordComponents.size() + 1;
            method.maxStack = 2;

            method.instructions = new InsnList() {{
                add(new VarInsnNode(Opcodes.ALOAD, 0));
                add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V"));

                int i = 1;

                for (var component : recordComponents) {
                    add(new VarInsnNode(Opcodes.ALOAD, 0));
                    add(new VarInsnNode(loadOf(component.descriptor), i++));

                    add(new FieldInsnNode(Opcodes.PUTFIELD, node.name, component.name, component.descriptor));
                }

                add(new InsnNode(Opcodes.RETURN));
            }};
        }

        node.methods.add(method);
    }

    /**
     * Generates {@code equals} and {@code hashCode}.
     */
    default void generatePOJO(ClassNode node, List<RecordComponentNode> recordComponents) {
        generatePOJOEquals(node, recordComponents);
        generatePOJOHashCode(node, recordComponents);
    }

    default void generatePOJOEquals(ClassNode node, List<RecordComponentNode> recordComponents) {
        var method = new MethodNode();

        method.name = "equals";
        method.desc = "(Ljava/lang/Object;)Z";

        method.access = Opcodes.ACC_PUBLIC | Opcodes.ACC_SYNTHETIC;

        method.maxLocals = 4;
        method.maxStack = 3;

        method.instructions = new InsnList() {{
            // -> "if (arg1 == null)"
            add(new VarInsnNode(Opcodes.ALOAD, 1));

            var cont1 = new LabelNode();
            add(new JumpInsnNode(Opcodes.IFNONNULL, cont1));

            // -> "    return false;"
            add(new LdcInsnNode(false));
            add(new InsnNode(Opcodes.IRETURN));
            add(new FrameNode(Opcodes.F_FULL, 2, new Object[]{ "user", "java/lang/Object" }, 0, new Object[]{}));
            add(cont1);

            // -> "if (arg1.getClass() != this.class)"
            add(new VarInsnNode(Opcodes.ALOAD, 1));
            add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/Object", "getClass", "()Ljava/lang/Class;"));
            add(new LdcInsnNode(Type.getObjectType(node.name)));

            var cont = new LabelNode();
            add(new JumpInsnNode(Opcodes.IF_ACMPEQ, cont));

            // -> "    return false;"
            add(new LdcInsnNode(false));
            add(new InsnNode(Opcodes.IRETURN));
            add(new FrameNode(Opcodes.F_FULL, 2, new Object[]{ "user", "java/lang/Object" }, 0, new Object[]{}));
            add(cont);

            // -> "arg1 = (this) arg1;"
            add(new VarInsnNode(Opcodes.ALOAD, 1));
            add(new TypeInsnNode(Opcodes.CHECKCAST, node.name));
            add(new VarInsnNode(Opcodes.ASTORE, 1));

            for (var component : recordComponents) {
                // put field value on stack

                add(new VarInsnNode(Opcodes.ALOAD, 0));
                add(new FieldInsnNode(Opcodes.GETFIELD, node.name, component.name, component.descriptor));

                if (component.descriptor.length() == 1) {
                    // -> "if (this.{} != arg1.{}())"
                    add(new VarInsnNode(storeOf(component.descriptor), 2));

                    add(new VarInsnNode(Opcodes.ALOAD, 1));
                    add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, node.name, component.name, "()" + component.descriptor));

                    add(new VarInsnNode(storeOf(component.descriptor), 3));
                    add(new VarInsnNode(loadOf(component.descriptor), 3));

                    add(new VarInsnNode(loadOf(component.descriptor), 2));

                    var pass = new LabelNode();
                    add(new JumpInsnNode(Opcodes.IF_ICMPEQ, pass));

                    // -> "    return false;"
                    add(new LdcInsnNode(false));
                    add(new InsnNode(Opcodes.IRETURN));
                    add(new FrameNode(Opcodes.F_FULL, 3, new Object[]{ "user", "user", 0 }, 0, new Object[]{}));
                    add(pass);
                } else {
                    // -> "if (!Objects.equals(this.{}, arg1.{}()))"
                    add(new VarInsnNode(Opcodes.ASTORE, 2));

                    add(new VarInsnNode(Opcodes.ALOAD, 1));
                    add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, node.name, component.name, "()" + component.descriptor));

                    add(new VarInsnNode(Opcodes.ALOAD, 2));
                    add(new MethodInsnNode(Opcodes.INVOKESTATIC, "java/util/Objects", "equals", "(Ljava/lang/Object;Ljava/lang/Object;)Z"));

                    var pass = new LabelNode();
                    add(new JumpInsnNode(Opcodes.IFNE, pass));

                    // -> "    return false;"
                    add(new LdcInsnNode(false));
                    add(new InsnNode(Opcodes.IRETURN));
                    add(new FrameNode(Opcodes.F_FULL, 3, new Object[]{ "user", "user", 0 }, 0, new Object[]{}));
                    add(pass);
                }
            }

            // -> "return true;"
            add(new LdcInsnNode(true));
            add(new InsnNode(Opcodes.IRETURN));
        }};

        node.methods.add(method);
    }

    default void generatePOJOHashCode(ClassNode node, List<RecordComponentNode> recordComponents) {
        var method = new MethodNode();

        method.name = "hashCode";
        method.desc = "()I";

        method.access = Opcodes.ACC_PUBLIC | Opcodes.ACC_SYNTHETIC;

        method.maxLocals = 1;
        method.maxStack = 4;

        method.instructions = new InsnList() {{
            // -> "return Objects.hash(new Object[]{ compA, compB, ... });"
            add(new LdcInsnNode(recordComponents.size()));
            add(new TypeInsnNode(Opcodes.ANEWARRAY, "java/lang/Object"));

            int i = 0;

            for (var comp : recordComponents) {
                add(new InsnNode(Opcodes.DUP));
                add(new LdcInsnNode(i++));
                add(new VarInsnNode(Opcodes.ALOAD, 0));
                add(new FieldInsnNode(Opcodes.GETFIELD, node.name, comp.name, comp.descriptor));

                autobox(this, comp.descriptor);

                add(new InsnNode(Opcodes.AASTORE));
            }

            add(new MethodInsnNode(Opcodes.INVOKESTATIC, "java/util/Objects", "hash", "([Ljava/lang/Object;)I"));
            add(new InsnNode(Opcodes.IRETURN));
        }};

        node.methods.add(method);
    }
}
