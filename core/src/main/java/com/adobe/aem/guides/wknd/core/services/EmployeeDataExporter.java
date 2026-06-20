package com.adobe.aem.guides.wknd.core.services;

import org.apache.sling.api.resource.ResourceResolver;

import com.google.gson.JsonObject;

/**
 * Service interface to export employee data.
 */
public interface EmployeeDataExporter {
    
    /**
     * Exports the employee data.
     * 
     * @param data     The JSON object containing employee details.
     * @param resolver The resource resolver to access JCR if needed.
     * @return true if successful, false otherwise.
     */
    boolean export(JsonObject data, ResourceResolver resolver);
}
