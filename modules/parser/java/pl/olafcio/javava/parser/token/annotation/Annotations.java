package pl.olafcio.javava.parser.token.annotation;

import pl.olafcio.javava.parser.token.TypeName;

import java.util.ArrayList;
import java.util.List;

public class Annotations {
    private final List<Annotation> annotations;

    public Annotations() {
        this.annotations = new ArrayList<>();
    }

    public Annotations(List<Annotation> annotations) {
        this.annotations = annotations;
    }

    public boolean isAnnotationPresent(TypeName value) {
        for (var ann : annotations)
            if (ann.getValue().equals(value))
                return true;

        return false;
    }

    public List<Annotation> getAnnotations() {
        return annotations;
    }
}
