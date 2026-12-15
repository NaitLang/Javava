package pl.olafcio.javava.compiler.parts;

import org.objectweb.asm.tree.ClassNode;
import pl.olafcio.javava.compiler.ICompiler;
import pl.olafcio.javava.compiler.parts.members.*;
import pl.olafcio.javava.parser.token.member._Member;
import pl.olafcio.javava.parser.token.members.*;

public interface CXMember extends ICompiler, CXMethod, CXField, CXAnnotationProperty, CXEnumConstant, CXRecordComponent {
    default void compileMember(_Member member, ClassNode node) {
        if (member instanceof Field field) {
            compileField(node, field);
        } else if (member instanceof Method method) {
            compileMethod(node, method);
        } else if (member instanceof AnnotationProperty property) {
            compileAnnotationProperty(node, property);
        } else if (member instanceof EnumConstant enumconst) {
            compileEnumConstant(node, enumconst);
        } else if (member instanceof RecordComponent component) {
            compileRecordComponent(node, component);
        }
    }
}
