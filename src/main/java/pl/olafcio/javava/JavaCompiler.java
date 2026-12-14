package pl.olafcio.javava;

import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;
import pl.olafcio.javava.classpath.Classpath;
import pl.olafcio.javava.classpath.ClasspathEntry;
import pl.olafcio.javava.compiler.Compiler;
import pl.olafcio.javava.error.ErrorCollection;
import pl.olafcio.javava.error.ErrorContainer;
import pl.olafcio.javava.lexer.Lexer;
import pl.olafcio.javava.lexer.LexerError;
import pl.olafcio.javava.parser.Parser;
import pl.olafcio.javava.parser.ParserError;
import pl.olafcio.javava.parser.document.Document;
import pl.olafcio.javava.parser.document.ImportAll;
import pl.olafcio.javava.parser.token.TypeName;
import pl.olafcio.javava.parser.token.type.UniqueType;

import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.SoftReference;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.function.Function;

/**
 * The class combining the lexer, parser and compiler.<br/>
 * Please note that <b>this is not thread-safe!</b>
 */
public class JavaCompiler {
    protected final Path workspace;
    protected       Path output;
    protected final List<ClasspathEntry> classpath;

    private static final ReferenceQueue<ClassNode> referenceQueue
                   = new ReferenceQueue<>();

    public static class Builder extends Classpath<Builder> {
        private Path workspace = null;

        public Builder workspace(Path path) {
            this.workspace = path;
            return this;
        }

        public JavaCompiler build() {
            return new JavaCompiler(workspace, this.getEntries());
        }
    }

    public JavaCompiler(@Nullable Path workspace, Classpath<?> classpath) {
        this.workspace = workspace;
        this.classpath = classpath.getEntries();
    }

    protected JavaCompiler(@Nullable Path workspace, List<ClasspathEntry> classpath) {
        this.workspace = workspace;
        this.classpath = classpath;
    }

    public byte[] compile(String text, String filename) {
        var node = compileASM(text, filename);
        var writer = new ClassWriter(0);

        node.accept(writer);

        return writer.toByteArray();
    }

    public byte[] compile(String text) {
        return compile(text, "<input>");
    }

    /**
     * @param text input file to compile
     * @param filename filename for errors
     * @param output output directory
     * @return slash-split package
     */
    public String compileTo(String text, String filename, Path output) throws IOException {
        this.output = output;

        var node = compileASM(text, filename);
        var writer = new ClassWriter(0);

        node.accept(writer);

        var directFile = output.resolve(node.name + ".class").toFile();
        if (!directFile.getParentFile().exists() && !directFile.getParentFile().mkdirs())
            throw new IOException("Failed to create '%s'".formatted(directFile.getParentFile().getAbsolutePath()));

        try (var stream = new FileOutputStream(directFile)) {
            stream.write(writer.toByteArray());
        }

        return node.name;
    }

    /**
     * @param text input file to compile
     * @param output output directory
     * @return slash-split package
     */
    public String compileTo(String text, Path output) throws IOException {
        return compileTo(text, "<input>", output);
    }

    // Generics, Satan Edition
    @SuppressWarnings("unchecked")
    protected <X extends Throwable, T extends ErrorContainer<X>, R> R check(T errorContainer, Function<T, R> val, Function<X, String> exceptionFilenameProvider) {
        var res = val.apply(errorContainer);

        var coll = (ErrorCollection) errorContainer.getErrorReporter();
        if (coll.isFailed()) {
            var errors = coll.getErrors();

            for (var err : errors) {
                printError(exceptionFilenameProvider.apply((X) err), err);
            }

            System.exit(10);
        }

        return res;
    }

    protected void printError(String filename, Throwable err) {
        System.out.println("\n --- " + filename + " ---\nerror: " + err.getLocalizedMessage());
    }

    private final HashMap<String, SoftReference<ClassNode>> classes
            = new HashMap<>();

    public ClassNode requestClass(String[] className) {
        try {
            return requestClass(new UniqueType(className));
        } catch (CompilationCNF e) {
            throw new CompilationError("Class not found", e);
        }
    }

    /**
     * Returns the class from cache, or if not found, tries to compile or find it.
     */
    protected ClassNode requestClass(TypeName typename) throws CompilationCNF {
        if (!(typename instanceof UniqueType uniq))
            throw new UnsupportedOperationException("Cannot request class with typename " + typename);

        var name = uniq.name();
        var soft = classes.get(name);

        if (soft == null) {
            return findClass(name);
        } else {
            var val = soft.get();
            if (val == null)
                return findClass(name);

            return val;
        }
    }

    /**
     * Tries to compile and find the class.
     * <ol>
     *     <li>Tries to find the class in source code and compile it;</li>
     *     <li>Tries to find the class in each classpath entry.</li>
     * </ol>
     * <p>
     * Then, caches the class.
     */
    protected ClassNode findClass(String[] array) throws CompilationCNF {
        var name = String.join("/", array);
        ClassNode node = null;

        try {
            node = compileClass(name);
        } catch (CompilationError e) {
            for (var cp : classpath) {
                try {
                    var file = cp.queryFile("/" + name + ".class");
                    var reader = new ClassReader(file);

                    node = new ClassNode();

                    reader.accept(node, 0);
                    break;
                } catch (IOException ignored) {
                    // Probably file not found.
                    // Either way, ignore..
                }
            }

            if (node == null)
                throw new CompilationCNF(String.join(".", array));
        }

        classes.put(name, new SoftReference<>(node, referenceQueue));

        return node;
    }

    protected CompilationError findClass_exc(String className) {
        return new CompilationError("Failed to find class '%s'".formatted(className));
    }

    public ClassNode compileASM(String text, String filename) {
        var lexed = check(new Lexer(text, filename), Lexer::run, LexerError::getFilename);
        var parsed = check(new Parser(lexed, filename), Parser::run, ParserError::getFilename);
        var compiled = new Compiler(parsed, filename, typename -> {
            return resolveClass(typename, parsed);
        }).run();

        return compiled;
    }

    /**
     * Tries to request the class:
     * <ol>
     *     <li>in imports;</li>
     *     <li>package classes;</li>
     *     <li>directly;</li>
     *     <li>from java.lang.</li>
     * </ol>
     */
    protected ClassNode resolveClass(TypeName typename, Document parsed) {
        Throwable cause = null;

        if (typename instanceof UniqueType uniq) {
            var imports = parsed.getImports();
            var unique = uniq.name();

            for (var imp : imports) {
                if (imp instanceof ImportAll) {
                    //
                    // import naitlang.annotation.*;
                    //

                    var pkg = imp.getPackage();
                    var array = new String[pkg.length + unique.length];

                    System.arraycopy(pkg, 0, array, 0, pkg.length);
                    System.arraycopy(unique, 0, array, pkg.length, unique.length);

                    try {
                        return requestClass(array);
                    } catch (CompilationError ignored) {
                        // Class not found, probably
                    }
                } else {
                    //
                    // import naitlang.annotation.EffectiveIn;
                    //

                    var pkg = imp.getPackage();
                    if (pkg[pkg.length - 1].equals(unique[0])) {
                        var array = new String[pkg.length - 1 + unique.length];

                        System.arraycopy(pkg, 0, array, 0, pkg.length - 1);
                        System.arraycopy(unique, 0, array, pkg.length - 1, unique.length);

                        try {
                            return requestClass(array);
                        } catch (CompilationError e) {
                            throw findClass_exc(e.getCause().getMessage());
                        }
                    }
                }
            }

            //
            // Same package
            //

            var pkg = parsed.getPackage();
            var array = new String[pkg.length + unique.length];

            System.arraycopy(pkg, 0, array, 0, pkg.length);
            System.arraycopy(unique, 0, array, pkg.length, unique.length);

            try {
                return requestClass(array);
            } catch (CompilationError e) {
                cause = e.getCause();
            }
        }

        //
        // Full name
        //

        try {
            return requestClass(typename);
        } catch (CompilationCNF e) {
            if (cause == null)
                cause = e;
        }

        //
        // java.lang
        //

        if (typename instanceof UniqueType uniq) {
            var unique = uniq.name();
            var array = new String[2 + unique.length];

            array[0] = "java";
            array[1] = "lang";
            System.arraycopy(unique, 0, array, 2, unique.length);

            try {
                return requestClass(array);
            } catch (CompilationError ignored) {
                // Class not found, probably
            }
        }

        throw findClass_exc(cause.getMessage());
    }

    public ClassNode compileASM(String text) {
        return compileASM(text, "<input>");
    }

    public ClassNode compileClass(String name) {
        var path = getPathOfClass(name);

        return compileFile(path);
    }

    protected ClassNode compileFile(Path path) {
        final String text;

        try {
            text = Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new CompilationError("Failed to compile class '%s' due to IOException".formatted(path.toAbsolutePath()), e);
        }

        return compileASM(text, path.toAbsolutePath().toString());
    }

    protected Path getPathOfClass(String name) {
        return workspace.resolve(name + ".java");
    }
}
