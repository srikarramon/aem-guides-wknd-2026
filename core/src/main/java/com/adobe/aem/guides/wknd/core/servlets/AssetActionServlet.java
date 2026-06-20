package com.adobe.aem.guides.wknd.core.servlets;

import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(
    service = Servlet.class,
    property = {
        "sling.servlet.methods=POST",
        "sling.servlet.paths=/bin/wknd/asset-action"
    }
)
public class AssetActionServlet extends SlingAllMethodsServlet {

    private static final Logger log = LoggerFactory.getLogger(AssetActionServlet.class);

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        JsonObject jsonResponse = new JsonObject();

        String action = request.getParameter("action");
        String targetPath = request.getParameter("targetPath");

        ResourceResolver resolver = request.getResourceResolver();

        try {
            if ("DELETE".equalsIgnoreCase(action)) {
                Resource assetResource = resolver.getResource(targetPath);
                if (assetResource != null) {
                    resolver.delete(assetResource);
                    resolver.commit();
                    jsonResponse.addProperty("status", "success");
                    jsonResponse.addProperty("message", "Successfully deleted asset.");
                } else {
                    sendError(response, jsonResponse, "Asset not found at path: " + targetPath, 404);
                    return;
                }
            } else if ("COPY".equalsIgnoreCase(action)) {
                String destinationPath = request.getParameter("destinationPath");
                if (destinationPath != null && destinationPath.endsWith("/") && destinationPath.length() > 1) {
                    destinationPath = destinationPath.substring(0, destinationPath.length() - 1);
                }
                
                Resource assetResource = resolver.getResource(targetPath);
                
                if (assetResource != null) {
                    if (resolver.getResource(destinationPath) == null) {
                        sendError(response, jsonResponse, "Destination folder does not exist: " + destinationPath, 400);
                        return;
                    }

                    String assetName = assetResource.getName();
                    String fullDestination = destinationPath + "/" + assetName;
                    
                    if (resolver.getResource(fullDestination) != null) {
                        int dotIndex = assetName.lastIndexOf(".");
                        if (dotIndex != -1) {
                            assetName = assetName.substring(0, dotIndex) + "-copy" + assetName.substring(dotIndex);
                        } else {
                            assetName = assetName + "-copy";
                        }
                        fullDestination = destinationPath + "/" + assetName;
                    }
                    
                    // Use JCR Workspace for extremely robust copying (bypasses Sling bugs)
                    javax.jcr.Session session = resolver.adaptTo(javax.jcr.Session.class);
                    session.getWorkspace().copy(targetPath, fullDestination);
                    // Workspace.copy auto-saves
                    
                    jsonResponse.addProperty("status", "success");
                    jsonResponse.addProperty("message", "Successfully copied asset to: " + fullDestination);
                } else {
                    sendError(response, jsonResponse, "Source asset not found.", 404);
                    return;
                }
            } else if ("MOVE".equalsIgnoreCase(action)) {
                String destinationPath = request.getParameter("destinationPath");
                if (destinationPath != null && destinationPath.endsWith("/") && destinationPath.length() > 1) {
                    destinationPath = destinationPath.substring(0, destinationPath.length() - 1);
                }
                
                Resource assetResource = resolver.getResource(targetPath);
                
                if (assetResource != null) {
                    if (resolver.getResource(destinationPath) == null) {
                        sendError(response, jsonResponse, "Destination folder does not exist: " + destinationPath, 400);
                        return;
                    }

                    String assetName = assetResource.getName();
                    String fullDestination = destinationPath + "/" + assetName;
                    
                    if (resolver.getResource(fullDestination) != null) {
                        int dotIndex = assetName.lastIndexOf(".");
                        if (dotIndex != -1) {
                            assetName = assetName.substring(0, dotIndex) + "-moved" + assetName.substring(dotIndex);
                        } else {
                            assetName = assetName + "-moved";
                        }
                        fullDestination = destinationPath + "/" + assetName;
                    }
                    
                    // Use JCR Session for extremely robust moving (bypasses Sling bugs)
                    javax.jcr.Session session = resolver.adaptTo(javax.jcr.Session.class);
                    session.move(targetPath, fullDestination);
                    session.save();
                    
                    jsonResponse.addProperty("status", "success");
                    jsonResponse.addProperty("message", "Successfully moved asset to: " + fullDestination);
                } else {
                    sendError(response, jsonResponse, "Source asset not found.", 404);
                    return;
                }
            } else {
                sendError(response, jsonResponse, "Invalid action specified.", 400);
                return;
            }

            response.setStatus(200);
            response.getWriter().write(jsonResponse.toString());

        } catch (Exception e) {
            log.error("Asset Action failed", e);
            sendError(response, jsonResponse, "Operation failed: " + e.getMessage(), 500);
        }
    }

    private void sendError(SlingHttpServletResponse response, JsonObject jsonResponse, String message, int status) throws IOException {
        jsonResponse.addProperty("status", "error");
        jsonResponse.addProperty("message", message);
        response.setStatus(status);
        response.getWriter().write(jsonResponse.toString());
    }
}
