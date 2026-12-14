package pl.olafcio.javava.compiler.parts;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AnnotationNode;
import pl.olafcio.javava.compiler.ICompiler;
import pl.olafcio.javava.parser.token.annotation.Annotation;
import pl.olafcio.javava.parser.token.annotation.Annotations;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public interface CXAnnotations extends ICompiler, CXDescriptor, CXConstant {
    default void doAnnotations(Annotations annotations, Consumer<AnnotationNode> invisible, Consumer<AnnotationNode> visible) {
        for (var ann : annotations.getAnnotations()) {
            var source = space().request(ann.getValue());
            var node = compileAnnotation(ann, source.name);

            var retention = RetentionPolicy.CLASS;
            for (var ann2 : source.visibleAnnotations) {
                if (ann2.desc.equals(Retention.class.descriptorString())) {
                    retention = RetentionPolicy.valueOf(((String[]) ann2.values.get(1))[1]);
                }
            }

            if (retention == RetentionPolicy.SOURCE)
                continue;
            else if (retention == RetentionPolicy.CLASS)
                invisible.accept(node);
            else if (retention == RetentionPolicy.RUNTIME)
                visible.accept(node);
        }
    }

    default void doAnnotations(Annotations annotations, List<AnnotationNode> invisible, List<AnnotationNode> visible) {
        doAnnotations(annotations, invisible::add, visible::add);
    }

    default AnnotationNode compileAnnotation(Annotation ann, String descriptor) {
        var node = new AnnotationNode(Opcodes.ASM9, descriptor);

        var input = ann.getArguments();
        var output = node.values = new ArrayList<>();

        for (var arg : input.entrySet()) {
            output.add(arg.getKey());
            output.add(compileConstant(arg.getValue()));
        }

        return node;
    }
}
