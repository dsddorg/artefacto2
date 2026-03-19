package prueba2.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.StepExecution;
import org.springframework.stereotype.Component;

/**
 * Listener that logs job start/end and prints a summary of exported records.
 */
@Component
public class JobCompletionNotificationListener implements JobExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(JobCompletionNotificationListener.class);

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info(">>> JOB STARTED: {}", jobExecution.getJobInstance().getJobName());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
            long written = jobExecution.getStepExecutions().stream()
                    .mapToLong(StepExecution::getWriteCount)
                    .sum();
            long filtered = jobExecution.getStepExecutions().stream()
                    .mapToLong(StepExecution::getFilterCount)
                    .sum();
            log.info(">>> JOB COMPLETED – {} persons exported to CSV ({} filtered out).", written, filtered);
        } else {
            log.warn(">>> JOB FINISHED with status: {}", jobExecution.getStatus());
        }
    }
}
