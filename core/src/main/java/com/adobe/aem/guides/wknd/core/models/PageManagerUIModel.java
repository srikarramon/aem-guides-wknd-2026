package com.adobe.aem.guides.wknd.core.models;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Model(
    adaptables = SlingHttpServletRequest.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class PageManagerUIModel {

    @SlingObject
    private ResourceResolver resourceResolver;

    // These values come from the component's cq:dialog
    @ValueMapValue
    private String basePath;

    @ValueMapValue
    private String defaultTemplate;

    private List<PageInfo> childPages = new ArrayList<>();

    @PostConstruct
    protected void init() {
        if (basePath != null && !basePath.isEmpty()) {
            PageManager pageManager = resourceResolver.adaptTo(PageManager.class);
            if (pageManager != null) {
                Page basePage = pageManager.getPage(basePath);
                if (basePage != null) {
                    Iterator<Page> children = basePage.listChildren();
                    while (children.hasNext()) {
                        Page child = children.next();
                        childPages.add(new PageInfo(child.getName(), child.getTitle(), child.getPath()));
                    }
                }
            }
        }
    }

    public String getBasePath() {
        return basePath;
    }

    public String getDefaultTemplate() {
        return defaultTemplate;
    }

    public List<PageInfo> getChildPages() {
        return childPages;
    }

    // Simple DTO to hold page info for the HTL
    public static class PageInfo {
        private String name;
        private String title;
        private String path;

        public PageInfo(String name, String title, String path) {
            this.name = name;
            this.title = title;
            this.path = path;
        }

        public String getName() { return name; }
        public String getTitle() { return title; }
        public String getPath() { return path; }
    }
}
