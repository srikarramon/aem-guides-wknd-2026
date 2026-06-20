package com.adobe.aem.guides.wknd.core.models;

import com.adobe.aem.guides.wknd.core.services.PageReaderService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.List;

@Model(
    adaptables = SlingHttpServletRequest.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class PageReaderModel {

    // Inject the PageReaderService OSGi service
    @OSGiService
    private PageReaderService pageReaderService;

    // Inject the configured parent path from the component dialog
    @ValueMapValue
    private String parentPath;

    private List<String> pageTitles;

    @PostConstruct
    protected void init() {
        // Fallback to a default path if the author hasn't configured one
        String pathToRead = (parentPath != null && !parentPath.isEmpty()) ? parentPath : "/content/wknd/us/en";
        
        if (pageReaderService != null) {
            pageTitles = pageReaderService.getChildPageTitles(pathToRead);
        }
    }

    public List<String> getPageTitles() {
        return pageTitles;
    }
    
    public String getParentPath() {
        return (parentPath != null && !parentPath.isEmpty()) ? parentPath : "/content/wknd/us/en";
    }
}
