package com.adobe.aem.guides.wknd.core.services.impl;

import com.adobe.aem.guides.wknd.core.services.ResourceResolverService;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * OSGi Service implementation to provide a Service Resource Resolver.
 */
@Component(service = ResourceResolverService.class, immediate = true)
public class ResourceResolverServiceImpl implements ResourceResolverService {

    private static final Logger log = LoggerFactory.getLogger(ResourceResolverServiceImpl.class);

    // The subservice name defined in the ServiceUserMapper configuration
    private static final String SUB_SERVICE = "wknd-service";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Override
    public ResourceResolver getServiceResourceResolver() throws LoginException {
        try {
            Map<String, Object> param = new HashMap<>();
            param.put(ResourceResolverFactory.SUBSERVICE, SUB_SERVICE);
            return resourceResolverFactory.getServiceResourceResolver(param);
        } catch (LoginException e) {
            log.error("Unable to obtain service resource resolver for subservice: {}", SUB_SERVICE, e);
            throw e;
        }
    }
}
