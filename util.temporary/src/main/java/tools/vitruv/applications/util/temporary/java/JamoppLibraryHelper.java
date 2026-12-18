package tools.vitruv.applications.util.temporary.java;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.emftext.language.java.JavaClasspath;

/**
 * This helper class allows loading the Java standard library in JaMoPP,
 * especially with Java 9 and above where the boot classpath was removed.
 */
public class JamoppLibraryHelper {

    private static final String STANDARD_LIBRARY_FOLDER_IN_HOME = "/jmods/";
    private static final String BASE_LIBRARY_NAME = "java.base";
    /** Modules exported from the runtime image, so that each module is exported only once. */
    private static final Map<String, Path> EXPORTED_MODULES = new ConcurrentHashMap<>();

    /**
     * Registers the Java standard library.
     * For Java 8 and below, this uses the standard deployed library.
     * For Java 9+, it registers the "java.base" module.
     */
    public static void registerStdLib() {
        final String javaVersion = System.getProperty("java.version");
        if (javaVersion.startsWith("1.")) {
            JavaClasspath.get().registerStdLib();
        } else {
            Set<JavaClasspath.Initializer> initializers = JavaClasspath.getInitializers();
            initializers.add(new JavaClasspath.Initializer() {
                @Override
                public void initialize(Resource resource) {
                    // No-op initializer
                }

                @Override
                public boolean requiresLocalClasspath() {
                    return false;
                }

                @Override
                public boolean requiresStdLib() {
                    return false;
                }
            });
            registerStdLibraryModule(BASE_LIBRARY_NAME);
        }
    }

    /**
     * Registers a Java standard library module (Java 9+ only).
     *
     * @param name Name of the module to register.
     * @throws IllegalStateException if Java version is < 9
     */
    public static void registerStdLibraryModule(final String name) {
        final String javaVersion = System.getProperty("java.version");
        if (javaVersion.startsWith("1.")) {
            throw new IllegalStateException("Modules can only be registered in Java version 9 and above");
        }

        String javaHome = System.getProperty("java.home");
        Path modulePath = Paths.get(javaHome, STANDARD_LIBRARY_FOLDER_IN_HOME, name + ".jmod");
        if (Files.isRegularFile(modulePath)) {
            JavaClasspath.get().registerClassifierJar(URI.createFileURI(modulePath.toString()), "classes/");
        } else {
            // JDK images may ship without the jmods folder (JEP 493, e.g. Temurin 24+), but every
            // runtime image provides its modules in the jrt file system
            Path moduleJar = EXPORTED_MODULES.computeIfAbsent(name, JamoppLibraryHelper::exportModuleFromRuntimeImage);
            JavaClasspath.get().registerClassifierJar(URI.createFileURI(moduleJar.toString()), "");
        }
    }

    /**
     * Copies the class files of a module of the running Java runtime image into a temporary JAR
     * file, as JaMoPP can only register classifiers from archives.
     *
     * @param name Name of the module to export.
     * @return Path to the temporary JAR file containing the module.
     */
    static Path exportModuleFromRuntimeImage(final String name) {
        Path moduleRoot = Paths.get(java.net.URI.create("jrt:/" + name));
        if (!Files.isDirectory(moduleRoot)) {
            throw new IllegalStateException("Module " + name + " is not part of the Java runtime image");
        }
        try {
            Path moduleJar = Files.createTempFile("jamopp-" + name + "-", ".jar");
            moduleJar.toFile().deleteOnExit();
            try (OutputStream out = Files.newOutputStream(moduleJar);
                    ZipOutputStream zip = new ZipOutputStream(out);
                    Stream<Path> files = Files.walk(moduleRoot)) {
                for (Path file : (Iterable<Path>) files.filter(Files::isRegularFile)::iterator) {
                    zip.putNextEntry(new ZipEntry(moduleRoot.relativize(file).toString()));
                    Files.copy(file, zip);
                    zip.closeEntry();
                }
            }
            return moduleJar;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not export module " + name + " from the Java runtime image", e);
        }
    }

    /**
     * Registers a local library (e.g., a JAR file).
     *
     * @param pathToLibrary Path to the archive containing Java classes/packages.
     */
    public static void registerLocalLibrary(final Path pathToLibrary) {
        JavaClasspath.get().registerClassifierJar(URI.createFileURI(pathToLibrary.toString()), "");
    }
}
