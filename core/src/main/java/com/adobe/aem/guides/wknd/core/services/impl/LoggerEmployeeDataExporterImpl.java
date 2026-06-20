package com.adobe.aem.guides.wknd.core.services.impl;

import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.guides.wknd.core.services.EmployeeDataExporter;
import com.google.gson.JsonObject;

@Component(service = EmployeeDataExporter.class, property = {
        Constants.SERVICE_RANKING + ":Integer=50"
})
@Designate(ocd = LoggerExporterConfig.class)
public class LoggerEmployeeDataExporterImpl implements EmployeeDataExporter {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggerEmployeeDataExporterImpl.class);
    
    private String logPrefix;

    @Activate
    @Modified
    protected void activate(LoggerExporterConfig config) {
        this.logPrefix = config.logPrefix();
        LOGGER.info("LoggerEmployeeDataExporterImpl activated with logPrefix: {}", this.logPrefix);
    }

    @Override
    public boolean export(JsonObject data, ResourceResolver resourceResolver) {
        // Just log the payload. Notice we aren't using the resolver because we don't hit the JCR.
        LOGGER.info("{} Payload: {}", logPrefix, data.toString());
        return true;
    }
}
