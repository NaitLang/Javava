module pl.olafcio.javava.compiler {
    requires pl.olafcio.javava.parser;
    requires org.jetbrains.annotations;
    requires org.objectweb.asm;
    requires org.objectweb.asm.tree;
    exports pl.olafcio.javava.compiler;
    exports pl.olafcio.javava.compiler.parts;
    exports pl.olafcio.javava.compiler.parts.members;
    opens pl.olafcio.javava.compiler;
    opens pl.olafcio.javava.compiler.parts;
    opens pl.olafcio.javava.compiler.parts.members;
}