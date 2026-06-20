package com.adobe.aem.guides.wknd.core.models;

import javax.annotation.PostConstruct;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ScriptVariable;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.wcm.api.Page;

@Model(
    adaptables = SlingHttpServletRequest.class, 
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class RequestDemoModel {

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestDemoModel.class);

    // 1. We get the request object itself using @Self
    @Self
    private SlingHttpServletRequest request;

    // 2. We can inject JCR properties from the resource (Sling Models handles this via the request's resource)
    @ValueMapValue
    private String defaultMessage;

    // 3. We can inject AEM Objects directly from Sling Bindings!
    @ScriptVariable
    private Page currentPage;

    private String promoCode;
    private boolean isPrintMode;
    private String requestPath;
    private String pageTitle;

    @PostConstruct
    protected void init() {
        LOGGER.info("RequestDemoModel initialized. I have full access to the HTTP Request!");

        // Use Case 1: Read a query parameter from the URL
        this.promoCode = request.getParameter("promoCode");
        if (this.promoCode == null) {
            this.promoCode = "None provided";
        }

        // Use Case 2: Check URL selectors
        String[] selectors = request.getRequestPathInfo().getSelectors();
        for (String selector : selectors) {
            if ("print".equals(selector)) {
                this.isPrintMode = true;
                break;
            }
        }

        // Use Case 3: Read exact path
        this.requestPath = request.getRequestPathInfo().getResourcePath();

        // Use Case 4: Utilize the injected Page object
        if (currentPage != null) {
            this.pageTitle = currentPage.getTitle();
        }
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public boolean isPrintMode() {
        return isPrintMode;
    }

    public String getRequestPath() {
        return requestPath;
    }

    public String getPageTitle() {
        return pageTitle;
    }
}
