package ua.duikt.classroom;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.classroom.Classroom;
import com.google.api.services.classroom.ClassroomScopes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileReader;
import java.io.Reader;
import java.nio.file.Path;
import java.util.List;

@Configuration
public class GoogleConfig {

    private static final List<String> SCOPES = List.of(
            ClassroomScopes.CLASSROOM_COURSES_READONLY,
            ClassroomScopes.CLASSROOM_STUDENT_SUBMISSIONS_ME_READONLY,
            ClassroomScopes.CLASSROOM_ANNOUNCEMENTS_READONLY);

    private static GoogleAuthorizationCodeFlow createFlow(String dir) throws Exception {
        GoogleClientSecrets secrets;
        try (Reader reader = new FileReader(Path.of(dir, "credentials.json").toFile())) {
            secrets = GoogleClientSecrets.load(GsonFactory.getDefaultInstance(), reader);
        }
        return new GoogleAuthorizationCodeFlow.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                secrets,
                SCOPES)
                .setDataStoreFactory(new FileDataStoreFactory(Path.of(dir, "tokens").toFile()))
                .setAccessType("offline")
                .build();
    }

    public static void login(String dir) throws Exception {
        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
        new AuthorizationCodeInstalledApp(createFlow(dir), receiver).authorize("user");
    }

    @Bean
    public Classroom classroom(@Value("${google.dir}") String dir) throws Exception {
        GoogleAuthorizationCodeFlow flow = createFlow(dir);
        Credential credential = flow.loadCredential("user");
        if (credential == null) {
            throw new IllegalStateException("Немає токена, спочатку виконайте: java -jar classroom-mcp-java.jar --auth");
        }
        return new Classroom.Builder(flow.getTransport(), flow.getJsonFactory(), credential)
                .setApplicationName("classroom-mcp-java")
                .build();
    }
}
