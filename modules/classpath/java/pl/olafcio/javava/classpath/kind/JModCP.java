package pl.olafcio.javava.classpath.kind;

import org.intellij.lang.annotations.Pattern;
import org.jetbrains.annotations.MustBeInvokedByOverriders;

import java.io.IOException;
import java.nio.file.Path;

public class JModCP extends JarCP {
    public JModCP(Path path) {
        super(path);
    }

    @Override
    @MustBeInvokedByOverriders
    public byte[] queryFile(@Pattern("^/.+") String path) throws IOException {
        return super.queryFile("/classes" + path);
    }
}
