package pl.olafcio.javava.parser.token.typeuse;

import pl.olafcio.javava.parser.token.BaseType;

public interface GenericTypeUse extends BaseType {
    public abstract class Related implements GenericTypeUse {
        private final TypeUse typeuse;

        public Related(TypeUse typeuse) {
            this.typeuse = typeuse;
        }

        public TypeUse getTypeUse() {
            return typeuse;
        }
    }

    public class Concrete extends Related {
        public Concrete(TypeUse typeuse) {
            super(typeuse);
        }
    }

    public class Wildcard implements GenericTypeUse {}

    public class WildcardExtends extends Related {
        public WildcardExtends(TypeUse typeuse) {
            super(typeuse);
        }
    }

    public class WildcardSuper extends Related {
        public WildcardSuper(TypeUse typeuse) {
            super(typeuse);
        }
    }
}
