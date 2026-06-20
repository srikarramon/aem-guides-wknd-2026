package com.adobe.aem.guides.wknd.core.services.impl;

import com.adobe.aem.guides.wknd.core.services.ReplicationDemoService;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationException;
import com.day.cq.replication.Replicator;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;
import java.util.HashMap;
import java.util.Map;

@Component(service = ReplicationDemoService.class)
public class ReplicationDemoServiceImpl implements ReplicationDemoService {

    private static final Logger log = LoggerFactory.getLogger(ReplicationDemoServiceImpl.class);

    // 1. Inject the AEM Replicator Service
    @Reference
    private Replicator replicator;

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    public boolean publishPage(String path) {
        log.info("Attempting to ACTIVATE path: {}", path);
        return performReplication(path, ReplicationActionType.ACTIVATE);
    }

    @Override
    public boolean unpublishPage(String path) {
        log.info("Attempting to DEACTIVATE path: {}", path);
        return performReplication(path, ReplicationActionType.DEACTIVATE);
    }

    /**
     * A helper method to perform the actual replication.
     */
    private boolean performReplication(String path, ReplicationActionType actionType) {
        // We use a service user to get a session with permissions to replicate
        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "wknd-service");

        try (ResourceResolver resolver = resolverFactory.getServiceResourceResolver(param)) {
            
            // 2. The Replicator API requires the raw JCR Session, NOT the ResourceResolver
            Session session = resolver.adaptTo(Session.class);
            
            if (session != null) {
                // 3. Execute the Replication
                // This will trigger the Replication Agents (e.g. Default Agent (publish))
                replicator.replicate(session, actionType, path);
                
                log.info("Successfully performed {} on {}", actionType, path);
                return true;
            }

        } catch (LoginException e) {
            log.error("Could not obtain service user session. Check 'wknd-service' mapping.", e);
        } catch (ReplicationException e) {
            // ReplicationExceptions happen if the agent is blocked, the user lacks permissions,
            // or the path does not exist.
            log.error("Replication failed for path: " + path, e);
        }
        
        return false;
    }
}
