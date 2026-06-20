package com.adobe.aem.guides.wknd.core.services;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;

/**
 * Service to obtain a Service Resource Resolver for the wknd-service user.
 */
public interface ResourceResolverService {
    
    /**
     * Gets the Service Resource Resolver for the 'wknd-service' subservice.
     * 
     * @return ResourceResolver bound to the service user
     * @throws LoginException if the resolver cannot be obtained
     */
    ResourceResolver getServiceResourceResolver() throws LoginException;
}
