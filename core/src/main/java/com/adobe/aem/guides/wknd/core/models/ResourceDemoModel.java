package com.adobe.aem.guides.wknd.core.models;

import javax.annotation.PostConstruct;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Model(
    adaptables = Resource.class, 
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ResourceDemoModel {

    private static final Logger LOGGER = LoggerFactory.getLogger(ResourceDemoModel.class);

    @ValueMapValue
    private String authorTitle;

    @ValueMapValue
    private String authorBio;

    @PostConstruct
    protected void init() {
        LOGGER.info("ResourceDemoModel initialized. Note: I only have access to JCR properties, not the web request!");
    }

    public String getAuthorTitle() {
        return authorTitle;
    }

    public String getAuthorBio() {
        return authorBio;
    }
}
