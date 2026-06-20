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

/**
 * Custom Workflow Process that injects default metadata upon creation
 * of a Page or an Asset.
 */
@Component(
    service = WorkflowProcess.class,
    property = {
        Constants.SERVICE_DESCRIPTION + "=WKND - Initial Metadata Injector Workflow Process",
        Constants.SERVICE_VENDOR + "=WKND",
        "process.label=WKND - Initial Metadata Injector" // Label in the Workflow UI
    }
)
public class InitialMetadataWorkflowProcess implements WorkflowProcess {

    private static final Logger log = LoggerFactory.getLogger(InitialMetadataWorkflowProcess.class);

    @Override
    public void execute(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap metaDataMap) throws WorkflowException {
        
        log.info(">>> Starting InitialMetadataWorkflowProcess execution <<<");

        String payloadType = workItem.getWorkflowData().getPayloadType();
        
        if (!"JCR_PATH".equals(payloadType)) {
            log.warn("Payload is not a JCR_PATH. Skipping metadata injection.");
            return;
        }
        
        String payloadPath = workItem.getWorkflowData().getPayload().toString();
        log.info("Processing Payload Path: {}", payloadPath);

        try (ResourceResolver resolver = workflowSession.adaptTo(ResourceResolver.class)) {
            
            if (resolver == null) {
                throw new WorkflowException("Could not adapt WorkflowSession to ResourceResolver.");
            }

            // Determine if the payload is an Asset or a Page
            Resource payloadResource = resolver.getResource(payloadPath);
            if (payloadResource == null) {
                log.warn("Payload resource {} does not exist.", payloadPath);
                return;
            }

            Resource metadataTarget = null;
            boolean isAsset = false;

            // Check if it's an Asset (has jcr:content/metadata)
            Resource assetMetadataNode = resolver.getResource(payloadPath + "/jcr:content/metadata");
            if (assetMetadataNode != null) {
                metadataTarget = assetMetadataNode;
                isAsset = true;
            } else {
                // Otherwise, treat it as a Page/Content node (has jcr:content)
                metadataTarget = resolver.getResource(payloadPath + "/jcr:content");
            }

            if (metadataTarget == null) {
                log.warn("Payload at {} does not have a valid content/metadata structure. Skipping.", payloadPath);
                return;
            }

            ModifiableValueMap properties = metadataTarget.adaptTo(ModifiableValueMap.class);
            
            if (properties != null) {
                if (isAsset) {
                    // Inject Asset-specific metadata
                    log.info("Identified payload as an ASSET. Injecting asset metadata.");
                    properties.put("wknd:assetStatus", "NEW");
                    properties.put("dc:rights", "WKND Copyright 2026");
                } else {
                    // Inject Page-specific metadata
                    log.info("Identified payload as a PAGE. Injecting page metadata.");
                    properties.put("wknd:pageStatus", "DRAFT");
                }
                
                resolver.commit();
                log.info("Successfully injected initial metadata at {}", metadataTarget.getPath());
            } else {
                log.error("Unable to adapt resource {} to ModifiableValueMap. Check workflow permissions.", metadataTarget.getPath());
            }

        } catch (PersistenceException e) {
            log.error("Failed to commit initial metadata to the JCR", e);
            throw new WorkflowException("Failed to save changes to the JCR", e);
        }
    }
}
