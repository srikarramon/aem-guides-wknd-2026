package com.adobe.aem.guides.wknd.core.jobs;

import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Consumes jobs with the topic 'wknd/job/email/send'.
 * Used to asynchronously send emails without blocking the main user request thread.
 */
@Component(
    service = JobConsumer.class,
    immediate = true,
    property = {
        JobConsumer.PROPERTY_TOPICS + "=wknd/job/email/send"
    }
)
public class EmailNotificationJobConsumer implements JobConsumer {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationJobConsumer.class);

    @Override
    public JobResult process(Job job) {
        // 1. Extract the payload properties that were passed when the job was created
        String recipient = job.getProperty("recipient", String.class);
        String subject = job.getProperty("subject", String.class);
        String message = job.getProperty("message", String.class);

        log.info(">>> STARTING JOB: Preparing to send email to {} <<<", recipient);

        try {
            // 2. Perform the heavy/slow task here (e.g., connect to SMTP server, render email template)
            // For demonstration, we simulate network latency with thread sleep
            Thread.sleep(2000); 
            
            log.info("EMAIL SENT SUCCESSFULLY! \nTo: {}\nSubject: {}\nMessage: {}", recipient, subject, message);
            
            // 3. Tell the JobManager the job was successful so it can be removed from the queue
            return JobResult.OK;
            
        } catch (InterruptedException e) {
            log.error("Job interrupted while sending email to {}", recipient, e);
            Thread.currentThread().interrupt();
            return JobResult.FAILED;
        } catch (Exception e) {
            log.error("Failed to send email to {}", recipient, e);
            // Tell the JobManager it failed. Depending on queue settings, it will automatically retry later!
            return JobResult.FAILED;
        }
    }
}
