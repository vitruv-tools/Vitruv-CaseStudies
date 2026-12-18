package tools.vitruv.applications.util.temporary.java;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.zip.ZipFile;

import org.eclipse.emf.common.util.URI;
import org.emftext.language.java.JavaClasspath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class JamoppLibraryHelperTest {

    @AfterEach
    void resetClasspath() {
        JavaClasspath.reset();
    }

    @Test
    void exportsModuleClassesFromRuntimeImage() throws IOException {
        Path moduleJar = JamoppLibraryHelper.exportModuleFromRuntimeImage("java.base");

        try (ZipFile zip = new ZipFile(moduleJar.toFile())) {
            assertNotNull(zip.getEntry("java/lang/Boolean.class"));
        }
    }

    @Test
    void rejectsModuleMissingFromRuntimeImage() {
        assertThrows(IllegalStateException.class,
                () -> JamoppLibraryHelper.exportModuleFromRuntimeImage("does.not.exist"));
    }

    @Test
    void registersStandardLibraryClassifiers() {
        JamoppLibraryHelper.registerStdLib();

        assertTrue(JavaClasspath.get().getURIMap()
                .containsKey(URI.createURI("pathmap:/javaclass/java.lang.Boolean.java")));
    }
}
