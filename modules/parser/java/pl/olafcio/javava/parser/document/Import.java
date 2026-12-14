package pl.olafcio.javava.parser.document;

public class Import {
    private final String[] _package;

    public Import(String[] _package) {
        this._package = _package;
    }

    public String[] getPackage() {
        return _package;
    }
}
