package com.adobe.aem.guides.wknd.core.models;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ScriptVariable;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * A Sling Model demonstrating the usage of both PageManager and Page APIs in AEM.
 */
@Model(
    adaptables = SlingHttpServletRequest.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class PageAPIDemoModel {

    private static final Logger log = LoggerFactory.getLogger(PageAPIDemoModel.class);

    @SlingObject
    private ResourceResolver resourceResolver;

    // AEM automatically provides the current page if adapting from SlingHttpServletRequest
    @ScriptVariable
    private Page currentPage;

    private String targetPageTitle;
    private String containingPagePath;
    private List<String> childPageTitles = new ArrayList<>();

    @PostConstruct
    protected void init() {
        log.info("Executing Page API Demonstration...");

        // ==========================================
        // 1. Using the PageManager API
        // ==========================================
        
        // Adapt the ResourceResolver to get the PageManager
        PageManager pageManager = resourceResolver.adaptTo(PageManager.class);
        
        if (pageManager != null) {
            // Demo 1A: Fetch any page by its absolute JCR path
            Page targetPage = pageManager.getPage("/content/wknd/us/en/magazine");
            if (targetPage != null) {
                this.targetPageTitle = targetPage.getTitle();
                log.info("PageManager found page: {}", targetPageTitle);
            }

            // Demo 1B: Find the containing page for a random component/resource
            // (If you pass a path to an image or a component, it walks up the tree to find the Page)
            Resource someComponent = resourceResolver.getResource("/content/wknd/us/en/jcr:content/root/container");
            if (someComponent != null) {
                Page containingPage = pageManager.getContainingPage(someComponent);
                if (containingPage != null) {
                    this.containingPagePath = containingPage.getPath();
                    log.info("Component belongs to page: {}", containingPagePath);
                }
            }
        }

        // ==========================================
        // 2. Using the Page API
        // ==========================================
        if (currentPage != null) {
            log.info("Current Page Name: {}", currentPage.getName());
            log.info("Current Page Path: {}", currentPage.getPath());
            log.info("Current Page Depth: {}", currentPage.getDepth());
            
            // Demo 2A: Iterate over direct child pages
            // You can optionally pass a Filter to listChildren() to only get pages matching certain criteria
            Iterator<Page> children = currentPage.listChildren();
            while (children.hasNext()) {
                Page child = children.next();
                childPageTitles.add(child.getTitle() + " (" + child.getPath() + ")");
            }

            // Demo 2B: Get the parent page
            Page parentPage = currentPage.getParent();
            if (parentPage != null) {
                log.info("Parent Page Title: {}", parentPage.getTitle());
            }
            
            // Demo 2C: Read custom properties from the page's jcr:content node
            String description = currentPage.getProperties().get("jcr:description", String.class);
            log.info("Page Description: {}", description);
        }
    }

    public String getTargetPageTitle() {
        return targetPageTitle;
    }

    public String getContainingPagePath() {
        return containingPagePath;
    }

    public List<String> getChildPageTitles() {
        return childPageTitles;
    }
}
