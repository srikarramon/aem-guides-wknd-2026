package com.adobe.aem.guides.wknd.core.workflows;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Calendar;

/**
 * Custom Workflow Process that updates the "reviewStatus" and "reviewDate" properties 
 * of the workflow payload based on arguments passed in the workflow model.
 */
@Component(
    service = WorkflowProcess.class,
    property = {
        Constants.SERVICE_DESCRIPTION + "=WKND - Review Status Setter Workflow Process",
        Constants.SERVICE_VENDOR + "=WKND",
        "process.label=WKND - Review Status Setter" // This label shows up in the AEM Workflow Model UI dropdown
    }
)
public class ReviewStatusWorkflowProcess implements WorkflowProcess {

    private static final Logger log = LoggerFactory.getLogger(ReviewStatusWorkflowProcess.class);

    @Override
    public void execute(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap metaDataMap) throws WorkflowException {
        
        log.info(">>> Starting ReviewStatusWorkflowProcess execution <<<");

        // 1. READ THE PAYLOAD
        // Extract the path of the payload (e.g., /content/wknd/us/en/magazine)
        String payloadType = workItem.getWorkflowData().getPayloadType();
        
        if (!"JCR_PATH".equals(payloadType)) {
            log.warn("Payload type is not JCR_PATH. Skipping process.");
            return;
        }
        
        String payloadPath = workItem.getWorkflowData().getPayload().toString();
        log.info("Processing Payload Path: {}", payloadPath);

        // 2. READ PROCESS ARGUMENTS
        // Authors can configure arguments in the Workflow Model UI step. 
        // e.g. "APPROVED" or "REJECTED"
        String reviewStatusArg = metaDataMap.get("PROCESS_ARGS", "PENDING");
        log.info("Process Argument Received: {}", reviewStatusArg);

        // 3. MODIFY THE JCR
        // Adapt the workflow session to a ResourceResolver to safely interact with the JCR
        try (ResourceResolver resolver = workflowSession.adaptTo(ResourceResolver.class)) {
            
            if (resolver == null) {
                throw new WorkflowException("Could not adapt WorkflowSession to ResourceResolver.");
            }

            // We want to write to the jcr:content node of the payload
            String targetPath = payloadPath + "/jcr:content";
            Resource contentResource = resolver.getResource(targetPath);

            if (contentResource == null) {
                log.warn("Payload does not have a jcr:content node (might be an empty folder). Skipping.");
                return;
            }

            // Adapt to ModifiableValueMap to perform writes
            ModifiableValueMap properties = contentResource.adaptTo(ModifiableValueMap.class);
            
            if (properties != null) {
                // Set the status based on the workflow argument
                properties.put("reviewStatus", reviewStatusArg);
                
                // Timestamp the exact moment the workflow ran
                properties.put("reviewDate", Calendar.getInstance());
                
                // Mandatory commit
                resolver.commit();
                log.info("Successfully updated review status to '{}' for {}", reviewStatusArg, targetPath);
            } else {
                log.error("Unable to adapt resource to ModifiableValueMap. Ensure the workflow user has write permissions.");
            }

        } catch (PersistenceException e) {
            log.error("Failed to save changes to the JCR", e);
            throw new WorkflowException("Failed to save changes to the JCR", e);
        }
    }
}
