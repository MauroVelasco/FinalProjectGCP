import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import java.util.Map;

public class FirestoreTestResource implements QuarkusTestResourceLifecycleManager {

    private static final GenericContainer<?> firestore =
            new GenericContainer<>("gcr.io/google.com/cloudsdktool/cloud-sdk:emulators")
                    .withExposedPorts(8080)
                    .withCommand("/bin/sh", "-c", "gcloud beta emulators firestore start --host-port=0.0.0.0:8080")
                    .waitingFor(Wait.forLogMessage(".*Dev App Server is now running.*", 1));

    @Override
    public Map<String, String> start() {
        firestore.start();
        String host = firestore.getHost();
        Integer port = firestore.getMappedPort(8080);

        System.out.println("Firestore Emulator started on " + host + ":" + port);

        // We override the configuration to point to the local emulator
        // instead of the real Google Cloud
        return Map.of(
                "quarkus.google.cloud.firestore.host", host + ":" + port,
                "quarkus.google.cloud.project-id", "test-project", // Dummy project ID
                "quarkus.google.cloud.service-account-location", "" // No auth needed for emulator
        );
    }

    @Override
    public void stop() {
        firestore.stop();
    }

}
