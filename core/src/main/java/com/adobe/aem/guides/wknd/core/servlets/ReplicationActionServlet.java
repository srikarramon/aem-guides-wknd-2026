package com.adobe.aem.guides.wknd.core.servlets;

import com.adobe.aem.guides.wknd.core.services.ReplicationDemoService;
import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(
    service = Servlet.class,
    property = {
        "sling.servlet.methods=POST",
        "sling.servlet.paths=/bin/wknd/replication-action"
    }
)
public class ReplicationActionServlet extends SlingAllMethodsServlet {

    private static final Logger log = LoggerFactory.getLogger(ReplicationActionServlet.class);

    // Reuse the powerful service we already created!
    @Reference
    private ReplicationDemoService replicationService;

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        JsonObject jsonResponse = new JsonObject();

        String action = request.getParameter("action");
        String targetPath = request.getParameter("targetPath");

        if (action == null || targetPath == null) {
            sendError(response, jsonResponse, "Missing action or targetPath.", 400);
            return;
        }

        try {
            boolean success = false;
            
            if ("ACTIVATE".equalsIgnoreCase(action)) {
                success = replicationService.publishPage(targetPath);
            } else if ("DEACTIVATE".equalsIgnoreCase(action)) {
                success = replicationService.unpublishPage(targetPath);
            } else {
                sendError(response, jsonResponse, "Invalid action specified. Use ACTIVATE or DEACTIVATE.", 400);
                return;
            }

            if (success) {
                jsonResponse.addProperty("status", "success");
                jsonResponse.addProperty("message", "Successfully executed " + action + " on " + targetPath);
                response.setStatus(200);
            } else {
                sendError(response, jsonResponse, "Replication failed. Check error logs.", 500);
            }

        } catch (Exception e) {
            log.error("Replication Action failed", e);
            sendError(response, jsonResponse, "Operation failed: " + e.getMessage(), 500);
        }

        response.getWriter().write(jsonResponse.toString());
    }

    private void sendError(SlingHttpServletResponse response, JsonObject jsonResponse, String message, int status) throws IOException {
        jsonResponse.addProperty("status", "error");
        jsonResponse.addProperty("message", message);
        response.setStatus(status);
    }
}
