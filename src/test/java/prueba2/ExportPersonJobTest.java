package prueba2;

import prueba2.entity.Person;
import prueba2.repository.PersonRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.JobRepositoryTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBatchTest
@SpringBootTest
@ActiveProfiles("test")
class ExportPersonJobTest {

    private static final Path OUTPUT_FILE = Path.of("output/persons-export.csv");

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private Job exportPersonJob;

    @Autowired
    private JobRepositoryTestUtils jobRepositoryTestUtils;

    @BeforeEach
    void setUp() {
        jobRepositoryTestUtils.removeJobExecutions();
        personRepository.deleteAll();

        // Seed the database with test data: 2 adults + 1 minor
        personRepository.saveAll(List.of(
                new Person("John", "Doe", "john.doe@example.com", 30),
                new Person("Jane", "Smith", "jane.smith@example.com", 25),
                new Person("Young", "Person", "young@example.com", 15)
        ));
    }

    @AfterEach
    void cleanUp() throws IOException {
        Files.deleteIfExists(OUTPUT_FILE);
    }

    @Test
    void jobCompletesSuccessfully() throws Exception {
        jobLauncherTestUtils.setJob(exportPersonJob);

        JobExecution jobExecution = jobLauncherTestUtils.launchJob();

        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(OUTPUT_FILE).exists();

        List<String> lines = Files.readAllLines(OUTPUT_FILE);
        assertThat(lines.get(0)).isEqualTo("id,firstName,lastName,email,age");
        // 2 adults should be exported (minor filtered out)
        assertThat(lines).hasSize(3); // header + 2 data rows
    }

    @Test
    void stepExportsOnlyAdults() throws Exception {
        jobLauncherTestUtils.setJob(exportPersonJob);

        JobExecution jobExecution = jobLauncherTestUtils.launchStep("exportPersonStep");

        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(OUTPUT_FILE).exists();

        List<String> lines = Files.readAllLines(OUTPUT_FILE);
        // No line should contain the minor's data
        assertThat(lines.stream().noneMatch(l -> l.contains("Young"))).isTrue();
    }
}
