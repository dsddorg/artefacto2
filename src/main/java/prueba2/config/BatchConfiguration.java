package prueba2.config;

import prueba2.entity.Person;
import prueba2.listener.JobCompletionNotificationListener;
import prueba2.processor.PersonItemProcessor;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.item.file.transform.DelimitedLineAggregator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch configuration that defines a single chunk-oriented step.
 *
 * <p>Flow: Database → {@code ItemReader} → {@code ItemProcessor} → {@code ItemWriter} (CSV)
 */
@Configuration
public class BatchConfiguration {

    private static final int CHUNK_SIZE = 2;

    /* --------------------------------------------------------- *
     *  READER – reads Person entities from the database          *
     * --------------------------------------------------------- */
    @Bean
    public JpaPagingItemReader<Person> reader(EntityManagerFactory entityManagerFactory) {
        return new JpaPagingItemReaderBuilder<Person>()
                .name("personJpaReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString("SELECT p FROM Person p")
                .pageSize(CHUNK_SIZE)
                .build();
    }

    /* --------------------------------------------------------- *
     *  WRITER – writes Person records to a CSV file              *
     * --------------------------------------------------------- */
    @Bean
    public FlatFileItemWriter<Person> writer() {
        BeanWrapperFieldExtractor<Person> fieldExtractor = new BeanWrapperFieldExtractor<>();
        fieldExtractor.setNames(new String[]{"id", "firstName", "lastName", "email", "age"});

        DelimitedLineAggregator<Person> lineAggregator = new DelimitedLineAggregator<>();
        lineAggregator.setDelimiter(",");
        lineAggregator.setFieldExtractor(fieldExtractor);

        return new FlatFileItemWriterBuilder<Person>()
                .name("personCsvWriter")
                .resource(new FileSystemResource("output/persons-export.csv"))
                .headerCallback(w -> w.write("id,firstName,lastName,email,age"))
                .lineAggregator(lineAggregator)
                .build();
    }

    /* --------------------------------------------------------- *
     *  STEP – chunk-oriented: read → process → write            *
     * --------------------------------------------------------- */
    @Bean
    public Step exportPersonStep(JobRepository jobRepository,
                                  PlatformTransactionManager transactionManager,
                                  JpaPagingItemReader<Person> reader,
                                  PersonItemProcessor processor,
                                  FlatFileItemWriter<Person> writer) {

        return new StepBuilder("exportPersonStep", jobRepository)
                .<Person, Person>chunk(CHUNK_SIZE, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skipLimit(5)
                .skip(Exception.class)
                .noSkip(IllegalStateException.class)
                .build();
    }

    /* --------------------------------------------------------- *
     *  JOB                                                       *
     * --------------------------------------------------------- */
    @Bean
    public Job exportPersonJob(JobRepository jobRepository,
                                Step exportPersonStep,
                                JobCompletionNotificationListener listener) {

        return new JobBuilder("exportPersonJob", jobRepository)
                .listener(listener)
                .start(exportPersonStep)
                .build();
    }
}
