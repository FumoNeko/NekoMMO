package defaults;

import java.io.*;
import java.nio.file.*;

public final class DefaultFiles {
    private DefaultFiles() {}

    /** If target doesn't exist, copy the bundled default into place. Never overwrites an existing file. */
    public static void ensure(Path target, String resourceName) throws IOException {
        if (Files.exists(target)) return;
        Files.createDirectories(target.toAbsolutePath().getParent());
        try (InputStream in = DefaultFiles.class.getResourceAsStream("/defaults/" + resourceName)) {
            if (in == null) throw new FileNotFoundException("Bundled default missing: " + resourceName);
            Files.copy(in, target);
        }
    }
}