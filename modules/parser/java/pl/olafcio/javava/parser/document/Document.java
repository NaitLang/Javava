package pl.olafcio.javava.parser.document;

import pl.olafcio.javava.parser.token.Element;

import java.util.List;

public class Document {
    private final String[] _package;
    private final List<Import> imports;
    private final Element type;

    public Document(String[] _package, List<Import> imports, Element type) {
        this._package = _package;
        this.imports = imports;
        this.type = type;
    }

    public String[] getPackage() {
        return _package;
    }

    public List<Import> getImports() {
        return imports;
    }

    public Element getType() {
        return type;
    }
}
