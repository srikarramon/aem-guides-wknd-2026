package com.adobe.aem.guides.wknd.core.schedulers;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.event.jobs.JobManager;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = Runnable.class, immediate = true)
@Designate(ocd = EmployeeDataSyncScheduler.Config.class)
public class EmployeeDataSyncScheduler implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmployeeDataSyncScheduler.class);

    @ObjectClassDefinition(name = "WKND Employee Data Sync Scheduler", description = "Periodic job to sync employee data")
    public @interface Config {
        @AttributeDefinition(name = "Cron Expression", description = "Cron-job expression")
        String scheduler_expression() default "0 * * * * ?"; // Every minute

        @AttributeDefinition(name = "Concurrent task", description = "Whether or not to schedule this task concurrently")
        boolean scheduler_concurrent() default false;
    }

    @Reference
    private JobManager jobManager;

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Activate
    protected void activate(Config config) {
        LOGGER.info("EmployeeDataSyncScheduler activated with cron: {}", config.scheduler_expression());
    }

    @Override
    @SuppressWarnings("deprecation")
    public void run() {
        LOGGER.info("EmployeeDataSyncScheduler is waking up to find unsynced employee data...");

        ResourceResolver resolver = null;
        try {
            try {
                // Try to use a service user
                Map<String, Object> param = new HashMap<>();
                param.put(ResourceResolverFactory.SUBSERVICE, "wknd-backend-service");
                resolver = resourceResolverFactory.getServiceResourceResolver(param);
            } catch (Exception e) {
                // Fallback to deprecated administrative resolver for local demo if service user is not mapped
                LOGGER.warn("Failed to get service resource resolver, falling back to administrative", e);
                resolver = resourceResolverFactory.getAdministrativeResourceResolver(null);
            }
            
            Resource damRoot = resolver.getResource("/content/dam/employeedetailes");
            if (damRoot != null) {
                Iterator<Resource> children = damRoot.listChildren();
                while (children.hasNext()) {
                    Resource child = children.next();
                    if (child.getName().endsWith(".json")) {
                        Resource jcrContent = child.getChild("jcr:content");
                        if (jcrContent != null) {
                            Boolean isSynced = jcrContent.getValueMap().get("synced", Boolean.class);
                            if (isSynced == null || !isSynced) {
                                LOGGER.info("Found unsynced employee record: {}. Firing Sling Job.", child.getPath());
                                
                                Map<String, Object> jobProps = new HashMap<>();
                                jobProps.put("payloadPath", child.getPath());
                                jobManager.addJob("wknd/job/employee/sync", jobProps);
                            }
                        }
                    }
                }
            } else {
                LOGGER.info("No employee details folder found yet at /content/dam/employeedetailes");
            }
        } catch (Exception e) {
            LOGGER.error("Error running EmployeeDataSyncScheduler", e);
        } finally {
            if (resolver != null && resolver.isLive()) {
                resolver.close();
            }
        }
    }
}
