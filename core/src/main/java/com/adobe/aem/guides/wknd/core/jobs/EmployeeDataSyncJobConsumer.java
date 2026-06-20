package com.adobe.aem.guides.wknd.core.jobs;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.IOUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventAdmin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.dam.api.Asset;
import com.day.cq.dam.api.Rendition;

@Component(
    service = JobConsumer.class,
    immediate = true,
    property = {
        JobConsumer.PROPERTY_TOPICS + "=wknd/job/employee/sync"
    }
)
public class EmployeeDataSyncJobConsumer implements JobConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmployeeDataSyncJobConsumer.class);
    private static final String MOCK_CRM_URL = "https://httpbin.org/post";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Reference
    private EventAdmin eventAdmin;

    @Override
    @SuppressWarnings("deprecation")
    public JobResult process(Job job) {
        String payloadPath = (String) job.getProperty("payloadPath");
        LOGGER.info("Starting processing for Employee Data Sync Job for path: {}", payloadPath);

        ResourceResolver resolver = null;
        try {
            try {
                // Try to use a service user
                Map<String, Object> param = new HashMap<>();
                param.put(ResourceResolverFactory.SUBSERVICE, "wknd-backend-service");
                resolver = resourceResolverFactory.getServiceResourceResolver(param);
            } catch (Exception e) {
                // Fallback to deprecated administrative resolver for local demo
                LOGGER.warn("Failed to get service resource resolver, falling back to administrative", e);
                resolver = resourceResolverFactory.getAdministrativeResourceResolver(null);
            }

            Resource jsonResource = resolver.getResource(payloadPath);
            if (jsonResource != null) {
                
                // 1. Read JSON data from the DAM asset
                Asset asset = jsonResource.adaptTo(Asset.class);
                String jsonData = "";
                if (asset != null) {
                    Rendition original = asset.getOriginal();
                    if (original != null) {
                        try (InputStream is = original.adaptTo(InputStream.class)) {
                            if (is != null) {
                                jsonData = IOUtils.toString(is, StandardCharsets.UTF_8);
                            }
                        }
                    }
                }

                // 2. Mock API call to CRM
                if (!jsonData.isEmpty()) {
                    LOGGER.info("Sending JSON to Mock CRM: {}", jsonData);
                    try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                        HttpPost httpPost = new HttpPost(MOCK_CRM_URL);
                        httpPost.setHeader("Content-type", "application/json");
                        httpPost.setEntity(new StringEntity(jsonData));
                        
                        try (CloseableHttpResponse httpResponse = httpClient.execute(httpPost)) {
                            if (httpResponse.getStatusLine().getStatusCode() == 200) {
                                LOGGER.info("Successfully received 200 OK from Mock CRM");
                                
                                // 3. Mark as synced in JCR
                                Resource jcrContent = jsonResource.getChild("jcr:content");
                                if (jcrContent != null) {
                                    ModifiableValueMap map = jcrContent.adaptTo(ModifiableValueMap.class);
                                    if (map != null) {
                                        map.put("synced", true);
                                        resolver.commit();
                                        LOGGER.info("Updated synced=true for {}", payloadPath);
                                        
                                        // 4. Fire OSGi Event
                                        Map<String, Object> eventProps = new HashMap<>();
                                        eventProps.put("payloadPath", payloadPath);
                                        eventProps.put("status", "SUCCESS");
                                        Event syncEvent = new Event("wknd/event/employee/synced", eventProps);
                                        eventAdmin.sendEvent(syncEvent);
                                        LOGGER.info("Fired OSGi Event: wknd/event/employee/synced");
                                        
                                        return JobResult.OK;
                                    }
                                }
                            } else {
                                LOGGER.error("CRM returned non-200 status code: {}", httpResponse.getStatusLine().getStatusCode());
                                return JobResult.FAILED; // Retry later
                            }
                        }
                    }
                } else {
                    LOGGER.error("Could not read JSON data from asset: {}", payloadPath);
                    return JobResult.CANCEL; // Don't retry if we can't read it
                }
            } else {
                LOGGER.error("Resource not found at path: {}", payloadPath);
                return JobResult.CANCEL; 
            }

        } catch (Exception e) {
            LOGGER.error("Error processing Sling Job for path: {}", payloadPath, e);
            return JobResult.FAILED; // Sling Job Manager will retry
        } finally {
            if (resolver != null && resolver.isLive()) {
                resolver.close();
            }
        }
        
        return JobResult.FAILED;
    }
}
