package com.adobe.aem.guides.wknd.core.services.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.guides.wknd.core.services.EmployeeDataExporter;
import com.day.cq.dam.api.AssetManager;
import com.google.gson.JsonObject;

@Component(service = EmployeeDataExporter.class, property = {
        Constants.SERVICE_RANKING + ":Integer=100"
})
@Designate(ocd = DamExporterConfig.class)
public class DamEmployeeDataExporterImpl implements EmployeeDataExporter {

    private static final Logger LOGGER = LoggerFactory.getLogger(DamEmployeeDataExporterImpl.class);
    
    private String damPath;

    @Activate
    @Modified
    protected void activate(DamExporterConfig config) {
        this.damPath = config.damPath();
        LOGGER.info("DamEmployeeDataExporterImpl activated with damPath: {}", this.damPath);
    }

    @Override
    public boolean export(JsonObject data, ResourceResolver resourceResolver) {
        try {
            String employeeId = data.has("employeeid") ? data.get("employeeid").getAsString() : "unknown";
            
            String jsonString = data.toString();
            InputStream is = new ByteArrayInputStream(jsonString.getBytes(StandardCharsets.UTF_8));

            // Check if folder exists
            Resource folderResource = resourceResolver.getResource(damPath);
            if (folderResource == null) {
                Resource damRoot = resourceResolver.getResource("/content/dam");
                if (damRoot != null) {
                    String folderName = damPath.substring(damPath.lastIndexOf('/') + 1);
                    Map<String, Object> folderProperties = new HashMap<>();
                    folderProperties.put("jcr:primaryType", "sling:Folder");
                    resourceResolver.create(damRoot, folderName, folderProperties);
                    resourceResolver.commit();
                } else {
                    LOGGER.error("/content/dam does not exist");
                    return false;
                }
            }

            AssetManager assetManager = resourceResolver.adaptTo(AssetManager.class);
            if (assetManager != null) {
                String assetPath = damPath + "/" + employeeId + ".json";
                assetManager.createAsset(assetPath, is, "application/json", true);
                LOGGER.info("Successfully exported data to DAM at {}", assetPath);
                return true;
            } else {
                LOGGER.error("AssetManager could not be adapted.");
            }
        } catch (Exception e) {
            LOGGER.error("Exception occurred while saving employee data to DAM", e);
        }
        return false;
    }
}
