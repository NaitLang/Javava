package pl.olafcio.javava.compiler;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.TypeReference;
import org.objectweb.asm.tree.*;
import pl.olafcio.javava.compiler.parts.CXAnnotations;
import pl.olafcio.javava.compiler.parts.CXMember;
import pl.olafcio.javava.compiler.parts.util.CXPOJO;
import pl.olafcio.javava.compiler.parts.CXTypeUses;
import pl.olafcio.javava.parser.document.Document;
import pl.olafcio.javava.parser.token.Element;
import pl.olafcio.javava.parser.token.Visibility;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.type.UniqueType;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Compiler implements ICompiler, CXAnnotations, CXTypeUses, CXMember, CXPOJO {
    protected final Document parsed;
    protected final String filename;

    @Override
    public Document parsed() {
        return parsed;
    }

    private final Space space;

    @Override
    public Space space() {
        return space;
    }

    public Compiler(Document document, String filename, Space space) {
        this.parsed = document;
        this.filename = filename;
        this.space = space;
    }

    public ClassNode run() {
        return new ClassNode(Opcodes.ASM9) {{
            name = makeNodeName1(parsed.getPackage()) + parsed.getType().name();
            superName = String.join("/", ((UniqueType) parsed.getType()._extends()
                                                                   .orElseGet(() -> new TypeUse(new UniqueType("java.lang.Object".split("\\.")), List.of(), new Annotations()))
                                                                   .getValue())
                                .name());
            access = makeOpcodes(parsed.getType());
            version = 69;
            interfaces = compileTypeUses(parsed.getType()._implements(), TypeReference.CLASS_EXTENDS, 1,
                                         invisibleTypeAnnotations, visibleTypeAnnotations);

            // Optional
            sourceFile = filename.substring(filename.lastIndexOf('/') + 1)
                                 .substring(filename.lastIndexOf('\\') + 1);

            // Annotations
            doAnnotations(
                    parsed().getType().annotations(),
                    invisibleAnnotations = new ArrayList<>(),
                    visibleAnnotations = new ArrayList<>()
            );

            // Body
            for (var member : parsed.getType().members())
                compileMember(member, this);

            // Synthetics Record
            if (parsed.getType() instanceof Element.Record) {
                generateTupleConstructor(this, recordComponents);

                //TODO Replace POJO generation with invokedynamics.
                generatePOJO(this, recordComponents);
            }
        }};
    }

    public String makeNodeName1(String[] pkg) {
        return Arrays.stream(pkg)
                     .map(s -> s + "/")
                     .collect(Collectors.joining());
    }

    public int makeOpcodes(Element element) {
        var op = 0;

        if (element.visibility() == Visibility.PUBLIC)
            op |= Opcodes.ACC_PUBLIC;
        else if (element.visibility() == Visibility.PRIVATE)
            op |= Opcodes.ACC_PRIVATE;
        else if (element.visibility() == Visibility.PROTECTED)
            op |= Opcodes.ACC_PROTECTED;

        if (element._static())
            op |= Opcodes.ACC_STATIC;

        if (element._final() || (element instanceof Element.Enum ||
                                 element instanceof Element.Record))
            op |= Opcodes.ACC_FINAL;

        op |= Opcodes.ACC_SUPER;

        if (element instanceof Element.Interface) {
            op |= Opcodes.ACC_INTERFACE;
            op |= Opcodes.ACC_ABSTRACT;
        } else if (element._abstract()) {
            op |= Opcodes.ACC_ABSTRACT;
        }

        if (element instanceof Element.Annotation) {
            op |= Opcodes.ACC_INTERFACE;
            op |= Opcodes.ACC_ABSTRACT;
            op |= Opcodes.ACC_ANNOTATION;
        } else if (element instanceof Element.Enum) {
            op |= Opcodes.ACC_ENUM;
        } else if (element instanceof Element.Record) {
            op |= Opcodes.ACC_RECORD;
        }

        return op;
    }
}
