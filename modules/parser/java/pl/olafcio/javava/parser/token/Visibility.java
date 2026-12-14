package pl.olafcio.javava.parser.token;

public class Visibility {
    private final String name;

    protected Visibility(String name) {
        this.name = name;
    }

    public static final Visibility PUBLIC = new Visibility("PUBLIC");
    public static final Visibility PROTECTED = new Visibility("PROTECTED");
    public static final Visibility PACKAGE_PRIVATE = new Visibility("PACKAGE_PRIVATE");
    public static final Visibility PRIVATE = new Visibility("PRIVATE");

    @Override
    public String toString() {
        return "Visibility[\"%s\"]".formatted(name);
    }
}
