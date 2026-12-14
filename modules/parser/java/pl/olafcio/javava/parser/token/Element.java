package pl.olafcio.javava.parser.token;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.member.*;
import pl.olafcio.javava.parser.token.parameters.generic.Generics;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.List;
import java.util.Optional;

@NotNullByDefault
public interface Element {
    Visibility visibility();
    String name();

    boolean _strictfp();
    default boolean _abstract() {
        return false;
    }
    default boolean _static() {
        return false;
    }
    default boolean _final() {
        return false;
    }
    default boolean _nonSealed() {
        return false;
    }
    default boolean _sealed() {
        return false;
    }

    List<? extends _Member> members();
    List<Element> subclasses();

    default Annotations annotations() {
        return new Annotations();
    }
    default Generics generics() {
        return new Generics();
    }

    default Optional<TypeUse> _extends() {
        return Optional.empty();
    }
    default           List<TypeUse> _implements() {
        return List.of();
    }
    default @Nullable List<TypeUse> _permits() {
        return null;
    }

    public record Class(Visibility visibility,
                        String name, Optional<TypeUse> _extends, List<TypeUse> _implements, @Nullable List<TypeUse> permits,
                        boolean _static, boolean _final, boolean _nonSealed, boolean _sealed, boolean _strictfp, boolean _abstract,
                        List<ClassMember> members, List<Element> subclasses,
                        Annotations annotations, Generics generics) implements Element {}

    public record Interface(Visibility visibility,
                            String name, Optional<TypeUse> _extends, @Nullable List<TypeUse> permits,
                            boolean _static, boolean _nonSealed, boolean _sealed, boolean _strictfp,
                            List<InterfaceMember> members,
                            Annotations annotations, Generics generics,
                            List<Element> subclasses) implements Element {}

    public record Record(Visibility visibility,
                         String name, List<TypeUse> _implements,
                         boolean _strictfp,
                         List<RecordMember> members,
                         Annotations annotations, Generics generics,
                         List<Element> subclasses) implements Element {}

    public record Annotation(Visibility visibility,
                             String name,
                             boolean _strictfp,
                             List<AnnotationMember> members,
                             Annotations annotations,
                             List<Element> subclasses) implements Element {}

    public record Enum(Visibility visibility,
                       String name, List<TypeUse> _implements,
                       boolean _strictfp,
                       List<EnumMember> members,
                       Annotations annotations,
                       List<Element> subclasses) implements Element {}
}
