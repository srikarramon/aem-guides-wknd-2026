package com.adobe.aem.guides.wknd.core.models;

import com.day.cq.tagging.InvalidTagFormatException;
import com.day.cq.tagging.Tag;
import com.day.cq.tagging.TagManager;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import java.security.AccessControlException;
import java.util.ArrayList;
import java.util.List;

/**
 * A Sling Model demonstrating the usage of the TagManager API in AEM.
 */
@Model(
    adaptables = SlingHttpServletRequest.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class TagManagerDemoModel {

    private static final Logger log = LoggerFactory.getLogger(TagManagerDemoModel.class);

    @SlingObject
    private ResourceResolver resourceResolver;

    private String resolvedTagTitle;
    private List<String> pageTags = new ArrayList<>();

    @PostConstruct
    protected void init() {
        log.info("Executing TagManager API Demonstration...");

        // 1. Adapt the ResourceResolver to get the TagManager
        TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
        
        if (tagManager != null) {
            
            // Demo 1: Resolve an existing Tag by its ID or absolute Path
            // Tag IDs usually look like "namespace:parent/child"
            String tagId = "wknd:activity/biking";
            Tag bikingTag = tagManager.resolve(tagId);
            
            if (bikingTag != null) {
                this.resolvedTagTitle = bikingTag.getTitle();
                log.info("Resolved Tag Title: {}", resolvedTagTitle);
                log.info("Tag Description: {}", bikingTag.getDescription());
                log.info("Tag Localized Title (es): {}", bikingTag.getLocalizedTitle(new java.util.Locale("es")));
                
                // You can also walk up the taxonomy tree
                Tag parentTag = bikingTag.getParent();
                if (parentTag != null) {
                    log.info("Parent Tag: {}", parentTag.getTagID());
                }
            }

            // Demo 2: Programmatically Create a New Tag
            try {
                // Creates a tag if it doesn't exist. Requires sufficient permissions!
                // The Session user must have write access under /content/cq:tags
                Tag newTag = tagManager.createTag("wknd:new-dynamic-tag", "New Dynamic Tag", "This tag was created via Java!");
                log.info("Successfully ensured tag exists: {}", newTag.getTagID());
            } catch (InvalidTagFormatException | AccessControlException e) {
                log.error("Failed to create tag programmatically", e);
            }

            // Demo 3: Get all tags applied to a specific Resource (like a Page)
            Resource magazinePage = resourceResolver.getResource("/content/wknd/us/en/magazine/jcr:content");
            if (magazinePage != null) {
                // tagManager.getTags automatically looks for the cq:tags property on the resource!
                Tag[] appliedTags = tagManager.getTags(magazinePage);
                for (Tag appliedTag : appliedTags) {
                    pageTags.add(appliedTag.getTitle() + " (" + appliedTag.getTagID() + ")");
                    log.info("Found applied tag: {}", appliedTag.getTagID());
                }
            }
        }
    }

    public String getResolvedTagTitle() {
        return resolvedTagTitle;
    }

    public List<String> getPageTags() {
        return pageTags;
    }
}
