package pl.olafcio.javava;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pl.olafcio.javava.classpath.Classpath;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

public class JavaCompilerMain {
    protected JavaCompilerMain() {}

    public static void main(String[] args) {
        new JavaCompilerMain().run(args);
    }

    public final void run(String[] args) {
        if (args.length == 0) {
            help();
            return;
        }

        var argparser = new ArgParser();

        var inputArg = argparser.newValue("-input");
        var outputArg = argparser.newValue("-output");
        var classpathArg = argparser.newValue("-classpath", false);
        var jreArg = argparser.newValue("-jre", false);
        var jmodArg = argparser.newValue("-jmod", false);
        var charsetArg = argparser.newValue("-charset", false);
        var noFatal = argparser.newSwitch("-nofatal");
        var noJDK = argparser.newSwitch("-nojdk");

        argparser.newCommand("-help", this::help);
        argparser.run(args);

        var charset = (charsetArg.get() == null)
                        ? StandardCharsets.UTF_8
                        : Charset.forName(charsetArg.get());

        var output = Path.of(outputArg.get());
        var files = inputArg.get().split(";");
        var cp = Classpath.create();

        if (classpathArg.get() != null)
            Arrays.stream(classpathArg.get().split(";"))
                  .map(Path::of)
                  .forEach(cp::jar);

        if (jreArg.get() != null)
            Arrays.stream(jreArg.get().split(";"))
                  .forEach(path -> {
                      try {
                          cp.jre(path);
                      } catch (IOException e) {
                          //noinspection RedundantStringFormatCall
                          System.out.println("error: failed to visit jre '%s' (required by argument)".formatted(path));
                          System.exit(4);
                      }
                  });

        if (jmodArg.get() != null)
            Arrays.stream(jmodArg.get().split(";"))
                  .map(Path::of)
                  .forEach(cp::jmod);

        if (!noJDK.get()) {
            try {
                cp.jre();
            } catch (IOException e) {
                System.out.println("error: failed to visit jre (required by stdlib)");
                System.exit(5);
            }
        }

        //TODO Threaded compilation
        for (var f : files) {
            final Path path;
            final Path workspace;

            if (!f.contains("::")) {
                path = Path.of(f);
                workspace = path;
            } else {
                var parts = f.split("::", 2);

                path = Path.of(parts[0]);
                workspace = Path.of(parts[1]);
            }

            if (Files.isDirectory(path)) {
                handleDirectory(path, workspace, charset, noFatal, cp, output);
            } else {
                handleFile(null, path, charset, cp, output);
            }
        }
    }

    protected void handleFile(Path workspace, Path path, Charset charset, Classpath<?> classpath, Path output) {
        final String content;
        try {
            content = Files.readString(path, charset);
        } catch (IOException e) {
            e.printStackTrace();

            //noinspection RedundantStringFormatCall
            System.out.println("error: failed to read '%s'".formatted(path.toAbsolutePath()));
            System.exit(3);

            return;
        }

        try {
            createCompiler(workspace, classpath).compileTo(content, path.toAbsolutePath().toString(), output);
        } catch (IOException e) {
            e.printStackTrace();

            //noinspection RedundantStringFormatCall
            System.out.println("error: failed to write into '%s'".formatted(output.toAbsolutePath()));
            System.exit(3);
        }
    }

    protected JavaCompiler createCompiler(Path workspace, Classpath<?> classpath) {
        return new JavaCompiler(workspace, classpath) {
            @Override
            protected CompilationError findClass_exc(String className) {
                //noinspection RedundantStringFormatCall
                System.out.println("error: failed to find class '%s' (required by import)".formatted(className));
                System.exit(2);

                return null;
            }
        };
    }

    protected void handleDirectory(Path path, Path workspace, Charset charset, AtomicBoolean noFatal, Classpath<?> classpath, Path output) {
        try {
            Files.walkFileTree(path, new FileVisitor<>() {
                @Override
                public @NotNull FileVisitResult preVisitDirectory(Path dir, @NotNull BasicFileAttributes attrs) throws IOException {
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public @NotNull FileVisitResult visitFile(Path file, @NotNull BasicFileAttributes attrs) throws IOException {
                    if (shouldCompile(file)) {
                        handleFile(workspace, file, charset, classpath, output);
                    }

                    return FileVisitResult.CONTINUE;
                }

                @Override
                public @NotNull FileVisitResult visitFileFailed(Path file, @NotNull IOException exc) throws IOException {
                    if (noFatal.get()) {
                        //noinspection RedundantStringFormatCall
                        System.out.println("warning: failed to visit file '%s'".formatted(file.toAbsolutePath()));
                    } else {
                        //noinspection RedundantStringFormatCall
                        System.out.println("error: failed to visit file '%s'".formatted(file.toAbsolutePath()));
                        System.exit(2);
                    }

                    return FileVisitResult.CONTINUE;
                }

                @Override
                public @NotNull FileVisitResult postVisitDirectory(Path dir, @Nullable IOException exc) throws IOException {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            if (noFatal.get()) {
                //noinspection RedundantStringFormatCall
                System.out.println("warning: failed to walk through '%s'".formatted(path.toAbsolutePath()));
            } else {
                e.printStackTrace();

                //noinspection RedundantStringFormatCall
                System.out.println("error: failed to walk through '%s'".formatted(path.toAbsolutePath()));
                System.exit(2);
            }
        }
    }

    protected boolean shouldCompile(Path file) {
        return file.getFileName().toString().endsWith(".java");
    }

    protected void help() {
        System.out.println("""
                           help:
                           
                           -input: list of files and directories to compile from
                           -output: path where built classes should be emitted
                           -classpath: paths of JAR files containing classes to be used for compilation
                           -jre: paths of JRT folders containing classes to be used for compilation
                           -jmod: paths of jmod files containing classes to be used for compilation
                           -charset: declares charset of input files
                           -nofatal: doesn't exit when an input file could not be walked through
                           -nojdk: omits the running java library (jre)
                           
                           packages currently have to match directory structure.
                           use '::' to provide the root folder (workspace) for each input.
                           """);
    }
}
