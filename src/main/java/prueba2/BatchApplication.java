package prueba2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Spring Boot application class for the batch process.
 * <p>
 * Enables Spring Batch, Feign Clients, and Scheduling capabilities.
 */
@SpringBootApplication
@EnableScheduling
public class BatchApplication {

    public static void main(String[] args) {
        System.exit(SpringApplication.exit(
                SpringApplication.run(BatchApplication.class, args)
        ));
    }
}
