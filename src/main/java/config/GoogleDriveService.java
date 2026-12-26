package config;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.FileContent;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.ServiceAccountCredentials;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.Properties;

public class GoogleDriveService {

    public static final String PROPERTIES_FILE = "googledrive.properties";
    public static final String PROP_CREDENTIALS_PATH = "drive.credentials.path";
    public static final String PROP_FILE_ID = "drive.file.id";

    private static final String APPLICATION_NAME = "MyJournal";
    private static final String SQLITE_MIME_TYPE = "application/x-sqlite3";

    private final Drive driveService;
    private final String fileId;
    private Path localDbFile;

    public GoogleDriveService(Drive driveService, String fileId) {
        this.driveService = driveService;
        this.fileId = fileId;
    }

    public static GoogleDriveService fromExternalProperties() throws IOException, GeneralSecurityException {
        File propertiesFile = resolveExternalFile(PROPERTIES_FILE, null);
        if (!propertiesFile.exists()) {
            throw new FileNotFoundException(
                    "Fichier de configuration Google Drive introuvable : " + propertiesFile.getAbsolutePath());
        }

        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(propertiesFile)) {
            props.load(fis);
        }

        String credentialsPath = getRequiredProperty(props, PROP_CREDENTIALS_PATH);
        String fileId = getRequiredProperty(props, PROP_FILE_ID);

        File credentialsFile = resolveExternalFile(credentialsPath, propertiesFile.getParentFile());
        if (!credentialsFile.exists()) {
            throw new FileNotFoundException(
                    "Fichier de clé du compte de service introuvable : " + credentialsFile.getAbsolutePath());
        }

        ServiceAccountCredentials credentials;
        try (FileInputStream fis = new FileInputStream(credentialsFile)) {
            credentials = (ServiceAccountCredentials) ServiceAccountCredentials.fromStream(fis)
                    .createScoped(Collections.singletonList(DriveScopes.DRIVE));
        }

        Drive drive = new Drive.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName(APPLICATION_NAME)
                .build();

        System.out.println("Configuration Google Drive chargée depuis " + propertiesFile.getAbsolutePath());
        return new GoogleDriveService(drive, fileId);
    }

    public Path downloadDatabase() throws IOException {
        Path tempFile = Files.createTempFile("myjournal-", ".db");
        try {
            try (OutputStream out = Files.newOutputStream(tempFile)) {
                driveService.files().get(fileId).executeMediaAndDownloadTo(out);
            }
            if (Files.size(tempFile) == 0) {
                throw new IOException("Le fichier téléchargé depuis Google Drive est vide (fileId=" + fileId + ").");
            }
            this.localDbFile = tempFile;
            System.out.println("Base SQLite téléchargée depuis Google Drive vers " + tempFile.toAbsolutePath());
            return tempFile;
        } catch (IOException | RuntimeException e) {
            try {
                Files.deleteIfExists(tempFile);
            } catch (IOException suppressed) {
                e.addSuppressed(suppressed);
            }
            throw e;
        }
    }

    public void uploadDatabase() throws IOException {
        if (localDbFile == null || !Files.exists(localDbFile)) {
            throw new IOException("Aucun fichier SQLite local à envoyer vers Google Drive.");
        }
        FileContent mediaContent = new FileContent(SQLITE_MIME_TYPE, localDbFile.toFile());
        driveService.files().update(fileId, null, mediaContent).execute();
        System.out.println("Base SQLite sauvegardée sur Google Drive (fileId=" + fileId + ").");
    }

    public void deleteLocalFile() {
        if (localDbFile != null) {
            try {
                Files.deleteIfExists(localDbFile);
            } catch (IOException e) {
                System.err.println("Impossible de supprimer le fichier temporaire : " + localDbFile + " (" + e.getMessage() + ")");
            }
            localDbFile = null;
        }
    }

    public Path getLocalDbFile() {
        return localDbFile;
    }

    void setLocalDbFile(Path localDbFile) {
        this.localDbFile = localDbFile;
    }

    public String getFileId() {
        return fileId;
    }

    static String getRequiredProperty(Properties props, String key) throws IOException {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IOException("Propriété manquante ou vide dans " + PROPERTIES_FILE + " : " + key);
        }
        return value.trim();
    }

    static File resolveExternalFile(String filePath, File baseDir) {
        File direct = new File(filePath);
        if (direct.isAbsolute()) {
            return direct;
        }
        if (baseDir != null) {
            File relativeToBase = new File(baseDir, filePath);
            if (relativeToBase.exists()) {
                return relativeToBase;
            }
        }
        String appPath = getApplicationPath();
        if (!appPath.isEmpty()) {
            File relativeToApp = new File(appPath, filePath);
            if (relativeToApp.exists()) {
                return relativeToApp;
            }
        }
        if (direct.exists()) {
            return direct;
        }
        return new File(baseDir != null ? baseDir : new File(appPath), filePath);
    }

    static String getApplicationPath() {
        try {
            String path = GoogleDriveService.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath();
            String parent = new File(path).getParent();
            return parent != null ? parent : "";
        } catch (Exception e) {
            return "";
        }
    }
}
