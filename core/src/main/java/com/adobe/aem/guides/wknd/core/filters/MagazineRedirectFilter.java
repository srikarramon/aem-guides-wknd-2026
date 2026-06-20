package com.adobe.aem.guides.wknd.core.filters;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.servlets.annotations.SlingServletFilter;
import org.apache.sling.servlets.annotations.SlingServletFilterScope;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * Sling Filter to intercept requests under /content/wknd/us/en/magazine and redirect them.
 */
@Component(
    service = Filter.class,
    property = {
        Constants.SERVICE_DESCRIPTION + "=Magazine Redirect Filter",
        Constants.SERVICE_RANKING + ":Integer=-700" // Run early in the chain
    }
)
@SlingServletFilter(
    scope = SlingServletFilterScope.REQUEST,
    pattern = "/content/wknd/us/en/magazine.*"
)
public class MagazineRedirectFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(MagazineRedirectFilter.class);
    
    // The target path to redirect users to
    private static final String REDIRECT_PATH = "/content/wknd/us/en/errors/500.html";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization code if needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // Ensure we are dealing with Sling requests/responses
        if (!(request instanceof SlingHttpServletRequest) || !(response instanceof SlingHttpServletResponse)) {
            chain.doFilter(request, response);
            return;
        }

        SlingHttpServletRequest slingRequest = (SlingHttpServletRequest) request;
        SlingHttpServletResponse slingResponse = (SlingHttpServletResponse) response;

        String requestPath = slingRequest.getRequestPathInfo().getResourcePath();

        // Double check the path just in case the filter pattern is overly broad
        if (requestPath.startsWith("/content/wknd/us/en/magazine")) {
            log.info("Intercepted request to {}. Redirecting to {}", requestPath, REDIRECT_PATH);
            
            // Issue a 302 Found redirect to the error page
            slingResponse.sendRedirect(REDIRECT_PATH);
            
            // Do NOT call chain.doFilter() after a redirect, or it will throw an IllegalStateException
            return; 
        }

        // If the path doesn't match, let the request continue normally
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Cleanup code if needed
    }
}
