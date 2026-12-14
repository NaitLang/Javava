package pl.olafcio.javava.compiler.parts.members;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.TypePath;
import org.objectweb.asm.TypeReference;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeAnnotationNode;
import pl.olafcio.javava.compiler.ICompiler;
import pl.olafcio.javava.compiler.parts.CXDescriptor;
import pl.olafcio.javava.compiler.parts.CXTypeUse;
import pl.olafcio.javava.parser.token.members.Method;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.ArrayList;
import java.util.List;

public interface CXMethod extends ICompiler, CXDescriptor, CXTypeUse {
    default void compileMethod(ClassNode node, Method method) {
        var invisible = new ArrayList<TypeAnnotationNode>();
        var visible = new ArrayList<TypeAnnotationNode>();

        node.methods.add(new MethodNode(
                Opcodes.ASM9,
                Opcodes.ACC_PUBLIC,
                method.getName(),
                "(" + compileMethodArgs(method, invisible, visible) + ")"
                             + compileMethodReturns(method, invisible, visible),
                null,
                null
        ) {{
            invisibleTypeAnnotations = invisible;
            visibleTypeAnnotations = visible;

            doAnnotations(method.getAnnotations(),
                          invisibleAnnotations = new ArrayList<>(),
                          visibleAnnotations = new ArrayList<>());
        }});
    }

    default String compileMethodArgs(Method method, List<TypeAnnotationNode> invisible, List<TypeAnnotationNode> visible) {
        var val = new StringBuilder();
        var i = 0;

        for (var arg : method.getArgs().values())
            val.append(compileTypeUse(
                    (TypeUse) arg.type(),
                    TypeReference.METHOD_FORMAL_PARAMETER,
                    TypePath.fromString(".".repeat(i++)),
                    invisible,
                    visible
            ));

        return val.toString();
    }

    default String compileMethodReturns(Method method, List<TypeAnnotationNode> invisible, List<TypeAnnotationNode> visible) {
        return compileTypeUse((TypeUse) method.getReturns(), TypeReference.METHOD_RETURN, null, invisible, visible);
    }
}
