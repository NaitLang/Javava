package pl.olafcio.javava.classpath.kind;

import org.intellij.lang.annotations.Pattern;
import org.jetbrains.annotations.MustBeInvokedByOverriders;
import pl.olafcio.javava.classpath.ClasspathEntry;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.util.HashMap;

public class JLinkCP implements ClasspathEntry {
    private final FileSystem fs;

    public JLinkCP(String javaHome) throws IOException {
        var env = new HashMap<String, String>();
        // set java.home property to be underlying java.home
        // so that jrt-fs.jar loading is exercised.
        env.put("java.home", javaHome);
        this.fs = FileSystems.newFileSystem(URI.create("jrt:/"), env);
    }

    @Override
    @MustBeInvokedByOverriders
    public byte[] queryFile(@Pattern("^/.+") String path) throws IOException {
        if (path.lastIndexOf('/') == 0)
            throw new IOException("JRE can't contain root-package files");

        var fspath = fs.getPath("/packages/" + path.substring(1, path.lastIndexOf("/"))
                                                        .replace('/', '.'));

        try (var modules = Files.list(fspath)) {
            var file = modules.map(module -> fs.getPath("/modules/" + module.getFileName().toString() + path))
                              .filter(Files::exists)
                              .findFirst()
                              .orElseThrow(() -> new FileNotFoundException("File '%s' not found".formatted(path)));

            return Files.readAllBytes(file);
        }
    }
}
