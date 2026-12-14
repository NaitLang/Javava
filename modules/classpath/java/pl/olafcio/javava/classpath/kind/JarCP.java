package pl.olafcio.javava.classpath.kind;

import org.intellij.lang.annotations.Pattern;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import pl.olafcio.javava.classpath.ClasspathEntry;

import java.io.IOException;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.SoftReference;
import java.nio.file.Path;
import java.util.zip.ZipFile;

public class JarCP implements ClasspathEntry {
    private final Path path;
    private SoftReference<ZipFile> zip = null;

    private static final ReferenceQueue<ZipFile> referenceQueue
            = new ReferenceQueue<>();

    public JarCP(Path path) {
        this.path = path;
    }

    public ZipFile openZip() throws IOException {
        if (zip == null) {
            var zip = new ZipFile(path.toFile());
            this.zip = new SoftReference<>(zip, referenceQueue);
            return zip;
        } else {
            return zip.get();
        }
    }

    @Override
    @MustBeInvokedByOverriders
    public byte[] queryFile(@Pattern("^/.+") String path) throws IOException {
        var zip = openZip();

        try (var stream = zip.getInputStream(zip.getEntry(path))) {
            return stream.readAllBytes();
        }
    }
}
