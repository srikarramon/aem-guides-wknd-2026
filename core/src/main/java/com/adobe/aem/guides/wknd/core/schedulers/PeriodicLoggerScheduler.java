package com.adobe.aem.guides.wknd.core.schedulers;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A simple Sling Scheduler that runs every 5 minutes.
 */
@Component(
    service = Runnable.class,
    immediate = true
)
@Designate(ocd = PeriodicLoggerScheduler.Config.class)
public class PeriodicLoggerScheduler implements Runnable {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private String customMessage;
    private boolean enabled;

    @ObjectClassDefinition(name = "WKND Periodic Logger Scheduler", description = "A scheduled task that runs periodically")
    public @interface Config {

        @AttributeDefinition(name = "Cron Expression", description = "Cron expression defining when this scheduler runs.")
        String scheduler_expression() default "0 */5 * * * ?"; // Runs every 5 minutes

        @AttributeDefinition(name = "Concurrent", description = "Whether or not to schedule this task concurrently.")
        boolean scheduler_concurrent() default false;

        @AttributeDefinition(name = "Enabled", description = "Enable or disable the scheduled task.")
        boolean enabled() default true;

        @AttributeDefinition(name = "Custom Message", description = "The message to log every 5 minutes.")
        String customMessage() default "WKND Scheduled Task Heartbeat - 5 mins elapsed!";
    }

    @Activate
    @Modified
    protected void activate(final Config config) {
        this.enabled = config.enabled();
        this.customMessage = config.customMessage();
        logger.info("PeriodicLoggerScheduler Activated. Enabled: {}, Cron: {}", this.enabled, config.scheduler_expression());
    }

    @Override
    public void run() {
        if (!enabled) {
            logger.debug("PeriodicLoggerScheduler is disabled. Skipping execution.");
            return;
        }
        
        // This is where custom scheduled logic executes!
        logger.info(">>> SCHEDULER EXECUTION: {} <<<", customMessage);
    }
}
