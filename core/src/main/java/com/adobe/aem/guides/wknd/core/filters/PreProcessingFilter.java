package com.adobe.aem.guides.wknd.core.filters;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.engine.EngineConstants;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.propertytypes.ServiceRanking;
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
 * Simple Sling Filter that demonstrates interception before a Servlet processes the request.
 */
@Component(
    service = Filter.class,
    property = {
        Constants.SERVICE_DESCRIPTION + "=WKND Pre-Processing Filter",
        EngineConstants.SLING_FILTER_SCOPE + "=" + EngineConstants.FILTER_SCOPE_REQUEST,
        EngineConstants.SLING_FILTER_PATTERN + "=/content/wknd/.*"
    }
)
@ServiceRanking(-700)
public class PreProcessingFilter implements Filter {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void doFilter(final ServletRequest request, final ServletResponse response,
                         final FilterChain filterChain) throws IOException, ServletException {

        final SlingHttpServletRequest slingRequest = (SlingHttpServletRequest) request;

        // 1. INTERCEPTION BEFORE THE SERVLET
        logger.info("Intercepted request BEFORE servlet processing: {}", slingRequest.getRequestURI());
        
        // Injecting a custom attribute that a Servlet or Sling Model can read later
        slingRequest.setAttribute("injected-by-filter", "This data was injected before the servlet!");

        // 2. PASS TO NEXT FILTER / SERVLET
        filterChain.doFilter(request, response);

        // 3. INTERCEPTION AFTER THE SERVLET
        logger.info("Request processing completed by servlet.");
    }

    @Override
    public void init(FilterConfig filterConfig) {}

    @Override
    public void destroy() {}
}
