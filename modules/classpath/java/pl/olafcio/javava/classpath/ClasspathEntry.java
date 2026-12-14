package pl.olafcio.javava.classpath;

import org.intellij.lang.annotations.Pattern;

import java.io.IOException;

public interface ClasspathEntry {
    byte[] queryFile(@Pattern("^/.+") String path) throws IOException;
}
