package config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class GoogleDriveServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void getRequiredPropertyReturnsTrimmedValue() throws IOException {
        Properties props = new Properties();
        props.setProperty("drive.file.id", "  1SulYmavw_vvUcX1ygRK6KXBYxbz4XjqW  ");
        assertEquals("1SulYmavw_vvUcX1ygRK6KXBYxbz4XjqW",
                GoogleDriveService.getRequiredProperty(props, "drive.file.id"));
    }

    @Test
    void getRequiredPropertyThrowsWhenMissingOrBlank() {
        Properties props = new Properties();
        assertThrows(IOException.class,
                () -> GoogleDriveService.getRequiredProperty(props, "drive.file.id"));

        props.setProperty("drive.file.id", "   ");
        assertThrows(IOException.class,
                () -> GoogleDriveService.getRequiredProperty(props, "drive.file.id"));
    }

    @Test
    void resolveExternalFilePrefersBaseDir() throws IOException {
        Path keyFile = tempDir.resolve("service-account.json");
        Files.write(keyFile, "{}".getBytes());

        File resolved = GoogleDriveService.resolveExternalFile("service-account.json", tempDir.toFile());
        assertEquals(keyFile.toFile().getAbsolutePath(), resolved.getAbsolutePath());
    }

    @Test
    void resolveExternalFileKeepsAbsolutePath() {
        File absFile = tempDir.resolve("abs-key.json").toFile();
        File resolved = GoogleDriveService.resolveExternalFile(absFile.getAbsolutePath(), null);
        assertEquals(absFile.getAbsolutePath(), resolved.getAbsolutePath());
    }

    @Test
    void deleteLocalFileRemovesTempFile() throws IOException {
        Path localDb = tempDir.resolve("myjournal-temp.db");
        Files.write(localDb, new byte[]{1, 2, 3});

        GoogleDriveService service = new GoogleDriveService(null, "test-id");
        service.setLocalDbFile(localDb);
        assertTrue(Files.exists(localDb));

        service.deleteLocalFile();
        assertFalse(Files.exists(localDb));
        assertNull(service.getLocalDbFile());
    }

    @Test
    void uploadDatabaseThrowsWithoutLocalFile() {
        GoogleDriveService service = new GoogleDriveService(null, "test-id");
        assertThrows(IOException.class, service::uploadDatabase);
    }
}
