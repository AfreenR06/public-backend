package ADproject.Grievance.Routing.Config;

import ADproject.Grievance.Routing.ML.GrievanceRouter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ApplicationStartup implements CommandLineRunner {

    @Autowired
    private GrievanceRouter grievanceRouter;

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting Grievance Routing Application initialization...");

        try {
            grievanceRouter.initialize();
            log.info("Grievance Router initialized successfully!");
        } catch (Exception e) {
            log.error("Error initializing Grievance Router", e);
        }

        log.info("Application startup completed!");
    }
}

