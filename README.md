# Spring Batch Export - Documentation

This is a **Spring Boot application** that demonstrates **chunk-oriented batch processing** using Spring Batch and Spring Data JPA.


The application reads person records from a PostgreSQL database, filters out minors (age < 18), and exports the remaining records to a CSV file in configurable chunks.


```
Database → JpaPagingItemReader → ItemProcessor (filter) → FlatFileItemWriter → CSV File
                         (chunk-oriented, size = 2)
```



- **[`Person`](src/main/java/entity/Person.java)**: JPA entity read from the database (id, firstName, lastName, email, age)


[`BatchConfiguration`](src/main/java/config/BatchConfiguration.java) defines:

- **Reader**: `JpaPagingItemReader<Person>` reads all persons from the database
- **Processor**: [`PersonItemProcessor`](src/main/java/processor/PersonItemProcessor.java) applies business logic:
  - Filters out minors (age < 18)
- **Writer**: `FlatFileItemWriter<Person>` writes to `output/persons-export.csv`
- **Step**: Chunk-oriented with size = 2
- **Job**: Named `exportPersonJob`


| Step | Description |
|------|-------------|
| Read | 2 Person entities per chunk from database |
| Process | Filter out minors (age < 18) |
| Write | Write to CSV file |
| Repeat | Until all records processed |


```
id,firstName,lastName,email,age
1,John,Doe,john.doe@example.com,30
2,Jane,Smith,jane.smith@example.com,25
```


[`JobCompletionNotificationListener`](src/main/java/listener/JobCompletionNotificationListener.java) logs:
- Job start/completion
- Total exported records
- Total filtered records


[`PersonRepository`](src/main/java/repository/PersonRepository.java) provides JPA access with custom queries:
- `findByLastName(String)`
- `findByAgeGreaterThan(int)`


[`application.yml`](src/main/resources/application.yml) contains:

- **Database**: PostgreSQL (configurable)
- **Hibernate**: `ddl-auto: update`, formatted SQL logging
- **Spring Batch**: Auto-initialize schema, run jobs on startup
- **Output**: `output/persons-export.csv`
- **Logging**: DEBUG for batch, INFO for framework


Two test suites validate the batch process:

1. **[`ExportPersonJobTest`](src/test/java/ExportPersonJobTest.java)**:
   - Seeds database with test data (2 adults + 1 minor)
   - Tests full job execution
   - Verifies CSV output file is created with header and correct row count
   - Tests step-level execution and filter logic

2. **[`PersonItemProcessorTest`](src/test/java/processor/PersonItemProcessorTest.java)**:
   - Tests adult pass-through
   - Tests minor filtering


```sh
# Build
mvn clean package

# Run
java -jar target/*.jar
```

The batch job runs automatically on startup. The output CSV will be created at `output/persons-export.csv`.