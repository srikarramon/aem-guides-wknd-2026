package com.adobe.aem.guides.wknd.core.services.impl;

import com.adobe.aem.guides.wknd.core.services.PageReaderService;
import com.adobe.aem.guides.wknd.core.services.ResourceResolverService;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

@Component(service = PageReaderService.class, immediate = true)
public class PageReaderServiceImpl implements PageReaderService {

    private static final Logger log = LoggerFactory.getLogger(PageReaderServiceImpl.class);

    // Inject the service we created earlier!
    @Reference
    private ResourceResolverService resourceResolverService;

    @Override
    public List<String> getChildPageTitles(String parentPath) {
        List<String> titles = new ArrayList<>();
        
        // Use try-with-resources to ensure the resolver is closed automatically
        try (ResourceResolver resolver = resourceResolverService.getServiceResourceResolver()) {
            
            Resource parentResource = resolver.getResource(parentPath);
            if (parentResource != null) {
                // Iterate through children
                for (Resource child : parentResource.getChildren()) {
                    // Check if it is an AEM Page
                    if ("cq:Page".equals(child.getResourceType())) {
                        Resource jcrContent = child.getChild("jcr:content");
                        if (jcrContent != null) {
                            ValueMap properties = jcrContent.getValueMap();
                            String title = properties.get("jcr:title", String.class);
                            // Fallback to node name if title is missing
                            titles.add(title != null ? title : child.getName());
                        }
                    }
                }
            } else {
                log.warn("Parent path does not exist or service user lacks permission: {}", parentPath);
            }
            
        } catch (LoginException e) {
            log.error("Unable to obtain ResourceResolver in PageReaderService", e);
        }
        
        return titles;
    }
}
