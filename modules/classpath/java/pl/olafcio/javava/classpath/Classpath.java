package pl.olafcio.javava.classpath;

import pl.olafcio.javava.classpath.kind.JLinkCP;
import pl.olafcio.javava.classpath.kind.JModCP;
import pl.olafcio.javava.classpath.kind.JarCP;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unchecked")
public abstract class Classpath<T extends Classpath<T>> {
    protected final ArrayList<ClasspathEntry> entries;

    protected Classpath() {
        this.entries = new ArrayList<>();
    }

    public static Classpath<?> create() {
        final class SClasspath extends Classpath<SClasspath> {}
        return new SClasspath();
    }

    /**
     * JAR file
     * <br/><br/>
     * These are used by practically everyone making apps for Java.<br/>
     * For example, if you need any libraries, you will probably use this method.
     */
    public T jar(Path path) {
        entries.add(new JarCP(path));
        return (T) this;
    }

    /**
     * Public runtime for Java <=8
     */
    public T rt(Path javaHome) {
        jar(javaHome.resolve("jre/lib/rt.jar"));
        return (T) this;
    }

    /**
     * JMOD file <i>(Java Module)</i>
     * <br/><br/>
     * These are included within some Java >=9 distributions.<br/>
     * They should contain content equivalent to {@link #jre(String) jlink(...)}.
     */
    public T jmod(Path path) {
        entries.add(new JModCP(path));
        return (T) this;
    }

    /**
     * JMODS directory
     * <br/><br/>
     * This takes all {@linkplain #jmod(Path) jmods} from a directory.
     */
    public T jmods(Path path) throws IOException {
        try (var files = Files.list(path)) {
            files.forEach(this::jmod);
        }

        return (T) this;
    }

    /**
     * JMODS for running Java
     * @see #jmods(Path javaHome)
     */
    public T jmods() throws IOException {
        jmods(Path.of(System.getProperty("java.home"))
                  .resolve("jmods"));

        return (T) this;
    }

    /**
     * Running JRE
     * @see #jre(String javaHome)
     */
    public T jre() throws IOException {
        jre(System.getProperty("java.home"));
        return (T) this;
    }

    /**
     * JRE
     * <br/><br/>
     * Uses classes from the given java home.<br/><br/>
     * This nowadays uses JLINK files.<br/>
     * These are specifically packed variants of all {@link #jmod(Path) jmods}.
     */
    public T jre(String javaHome) throws IOException {
        entries.add(new JLinkCP(javaHome));
        return (T) this;
    }

    public List<ClasspathEntry> getEntries() {
        return entries;
    }
}
