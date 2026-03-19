package prueba2.processor;

import prueba2.entity.Person;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

/**
 * Filters persons read from the database before writing to CSV.
 * Business rule: exclude minors (age &lt; 18).
 */
@Component
public class PersonItemProcessor implements ItemProcessor<Person, Person> {

    private static final Logger log = LoggerFactory.getLogger(PersonItemProcessor.class);

    @Override
    public Person process(Person item) {
        if (item.getAge() < 18) {
            log.info("Filtering out minor: {} {}", item.getFirstName(), item.getLastName());
            return null;
        }

        log.debug("Passing through: {} {}", item.getFirstName(), item.getLastName());
        return item;
    }
}
