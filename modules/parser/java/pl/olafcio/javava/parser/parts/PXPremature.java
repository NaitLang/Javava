package pl.olafcio.javava.parser.parts;

import pl.olafcio.javava.lexer.token.Keyword;
import pl.olafcio.javava.lexer.token.LexerToken;
import pl.olafcio.javava.lexer.token.Soft;
import pl.olafcio.javava.parser.IParser;
import pl.olafcio.javava.parser.parts.keyword.PXKeyword;
import pl.olafcio.javava.parser.parts.keyword.PXModifier;
import pl.olafcio.javava.parser.parts.parameter.PXGenerics;
import pl.olafcio.javava.parser.token.Visibility;
import pl.olafcio.javava.parser.token.annotation.Annotations;
import pl.olafcio.javava.parser.token.parameters.generic.Generics;
import pl.olafcio.javava.parser.token.typeuse.TypeUse;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public interface PXPremature extends IParser, PXVisibility, PXModifier, PXKeyword, PXGenerics {
    public interface FreelyClosable extends AutoCloseable {
        @Override
        void close();
    }

    public static final class PrematureMember {
        private final Visibility visibility;
        private final Modifiers modifiers;
        private final Generics generics;
        private       TypeUse type;
        private final String name;
        private final Annotations annotations;
        private final IParser parent;

        private PrematureMember(Visibility visibility, Modifiers modifiers, Generics generics, TypeUse type,
                               String name, Annotations annotations, IParser parent)
        {
            this.visibility = visibility;
            this.modifiers = modifiers;
            this.generics = generics;
            this.type = type;
            this.name = name;
            this.annotations = annotations;
            this.parent = parent;
        }

        private List<Keyword> recorder = null;

        public boolean is(Keyword keyword) {
            if (recorder != null)
                recorder.add(keyword);

            return modifiers.get(keyword);
        }

        public Visibility visibility() {
            return visibility;
        }

        public Generics generics() {
            return generics;
        }

        public TypeUse type() {
            return type;
        }

        public void setType(TypeUse type) {
            this.type = type;
        }

        public String name() {
            return name;
        }

        public Annotations annotations() {
            return annotations;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == this) return true;
            if (obj == null || obj.getClass() != this.getClass()) return false;
            var that = (PrematureMember) obj;
            return Objects.equals(this.visibility, that.visibility) &&
                   Objects.equals(this.modifiers, that.modifiers) &&
                   Objects.equals(this.generics, that.generics) &&
                   Objects.equals(this.type, that.type) &&
                   Objects.equals(this.name, that.name) &&
                   Objects.equals(this.annotations, that.annotations);
        }

        @Override
        public int hashCode() {
            return Objects.hash(visibility, modifiers, generics, type, name, annotations);
        }

        @Override
        public String toString() {
            return "PrematureMember[" +
                    "visibility=" + visibility + ", " +
                    "modifiers=" + modifiers + ", " +
                    "generics=" + generics + ", " +
                    "type=" + type + ", " +
                    "name=" + name + ", " +
                    "annotations=" + annotations + ']';
        }

        public FreelyClosable restrictKeywords() {
            PrematureMember.this.recorder = new ArrayList<>();

            return new FreelyClosable() {
                @Override
                public void close() {
                    for (var kw : PrematureMember.this.recorder)
                        if (kw.getSoft().ordinal() < Soft.NO.ordinal() && !modifiers.containsKey(new LexerToken.SoftKeyword(kw)))
                            parent.addError("Modifier '%s' not allowed here".formatted(kw));
                        else if (kw.getSoft().ordinal() >= Soft.NO.ordinal() && !modifiers.containsKey(new LexerToken.Keyword(kw)))
                            parent.addError("Modifier '%s' not allowed here".formatted(kw));

                    PrematureMember.this.recorder = null;
                }
            };
        }
    }

    default PrematureMember handlePrematureMember(Annotations memberAnnotations) {
        var memberVisibility = handleVisibility();
        var memberModifiers = collectModifiers(memberAnnotations);
        var memberGenerics = handleGenerics();
        var memberType = handleTypeUse();
        var memberName = consumeSoft(Soft.METHOD_ONLY);

        return new PrematureMember(memberVisibility, memberModifiers, memberGenerics, memberType, memberName, memberAnnotations, this);
    }
}
