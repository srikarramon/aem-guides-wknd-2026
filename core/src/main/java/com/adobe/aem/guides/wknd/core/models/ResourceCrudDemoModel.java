package com.adobe.aem.guides.wknd.core.models;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A highly educational Sling Model demonstrating the ResourceResolver CRUD API.
 * NOTE: While this is a Sling Model, in real-world scenarios, modifying data (Create/Update/Delete)
 * should be handled by POST Servlets or OSGi Services, not in models accessed during GET requests.
 */
@Model(
    adaptables = SlingHttpServletRequest.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ResourceCrudDemoModel {

    private static final Logger LOGGER = LoggerFactory.getLogger(ResourceCrudDemoModel.class);

    @SlingObject
    private SlingHttpServletRequest request;

    @SlingObject
    private ResourceResolver resolver;

    private String statusMessage = "No action performed. Append ?crudAction=create, read, update, or delete to the URL.";

    @PostConstruct
    protected void init() {
        String action = request.getParameter("crudAction");
        
        // We will perform actions against a temporary node under the current page
        String parentPath = request.getResource().getPath();
        String nodeName = "myDemoNode";
        String fullPath = parentPath + "/" + nodeName;

        if ("create".equalsIgnoreCase(action)) {
            boolean success = createNode(parentPath, nodeName, "Hello World!");
            statusMessage = success ? "Successfully created node at: " + fullPath : "Failed to create node.";
        } else if ("read".equalsIgnoreCase(action)) {
            String title = readNodeTitle(fullPath);
            statusMessage = title != null ? "Read title: '" + title + "' from node: " + fullPath : "Node not found.";
        } else if ("update".equalsIgnoreCase(action)) {
            boolean success = updateNodeTitle(fullPath, "Updated Title at " + System.currentTimeMillis());
            statusMessage = success ? "Successfully updated node title at: " + fullPath : "Failed to update node.";
        } else if ("delete".equalsIgnoreCase(action)) {
            boolean success = deleteNode(fullPath);
            statusMessage = success ? "Successfully deleted node at: " + fullPath : "Failed to delete node.";
        }
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    /**
     * CREATE: Creates a new node in the JCR.
     */
    public boolean createNode(String parentPath, String nodeName, String title) {
        try {
            Resource parentResource = resolver.getResource(parentPath);
            if (parentResource == null) {
                LOGGER.error("Parent resource does not exist: {}", parentPath);
                return false;
            }

            Map<String, Object> properties = new HashMap<>();
            properties.put("jcr:primaryType", "nt:unstructured");
            properties.put("title", title);
            properties.put("createdBy", "ResourceCrudDemoModel");

            // Execute Create
            Resource newResource = resolver.create(parentResource, nodeName, properties);
            
            // ALWAYS commit when mutating the repository
            resolver.commit();
            LOGGER.info("Successfully created node at {}", newResource.getPath());
            return true;

        } catch (PersistenceException e) {
            LOGGER.error("Failed to create node at {}/{}", parentPath, nodeName, e);
            revertChanges();
            return false;
        }
    }

    /**
     * READ: Reads a property from an existing node.
     */
    public String readNodeTitle(String nodePath) {
        Resource resource = resolver.getResource(nodePath);
        if (resource != null) {
            // Use ValueMap to read properties
            ValueMap properties = resource.getValueMap();
            return properties.get("title", String.class);
        }
        return null;
    }

    /**
     * UPDATE: Updates a property on an existing node.
     */
    public boolean updateNodeTitle(String nodePath, String newTitle) {
        try {
            Resource resource = resolver.getResource(nodePath);
            if (resource == null) {
                LOGGER.error("Resource does not exist: {}", nodePath);
                return false;
            }

            // Must adapt to ModifiableValueMap to write properties!
            ModifiableValueMap properties = resource.adaptTo(ModifiableValueMap.class);
            if (properties != null) {
                properties.put("title", newTitle);
                
                // ALWAYS commit when mutating the repository
                resolver.commit();
                LOGGER.info("Successfully updated title for node {}", nodePath);
                return true;
            } else {
                LOGGER.error("Resource at {} cannot be adapted to ModifiableValueMap (check permissions)", nodePath);
                return false;
            }

        } catch (PersistenceException e) {
            LOGGER.error("Failed to update node at {}", nodePath, e);
            revertChanges();
            return false;
        }
    }

    /**
     * DELETE: Deletes an existing node from the JCR.
     */
    public boolean deleteNode(String nodePath) {
        try {
            Resource resource = resolver.getResource(nodePath);
            if (resource != null) {
                
                // Execute Delete
                resolver.delete(resource);
                
                // ALWAYS commit when mutating the repository
                resolver.commit();
                LOGGER.info("Successfully deleted node {}", nodePath);
                return true;
            }
            return false;
        } catch (PersistenceException e) {
            LOGGER.error("Failed to delete node at {}", nodePath, e);
            revertChanges();
            return false;
        }
    }

    /**
     * Helper method to revert uncommitted changes in the session if an error occurs.
     */
    private void revertChanges() {
        if (resolver.hasChanges()) {
            resolver.revert();
            LOGGER.info("Reverted uncommitted changes due to an error.");
        }
    }
}
