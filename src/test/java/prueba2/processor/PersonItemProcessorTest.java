package prueba2.processor;

import prueba2.entity.Person;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PersonItemProcessorTest {

    private final PersonItemProcessor processor = new PersonItemProcessor();

    @Test
    void processPassesThroughAdult() {
        Person person = new Person("John", "Doe", "john.doe@example.com", 30);

        Person result = processor.process(person);

        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getLastName()).isEqualTo("Doe");
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(result.getAge()).isEqualTo(30);
    }

    @Test
    void processFiltersOutMinors() {
        Person person = new Person("Young", "Person", "young@example.com", 15);

        Person result = processor.process(person);

        assertThat(result).isNull();
    }
}
