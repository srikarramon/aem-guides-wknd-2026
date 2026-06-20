package com.adobe.aem.guides.wknd.core.servlets;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.day.cq.wcm.api.WCMException;
import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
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
        "sling.servlet.paths=/bin/wknd/pagemanager-action"
    }
)
public class PageManagerActionServlet extends SlingAllMethodsServlet {

    private static final Logger log = LoggerFactory.getLogger(PageManagerActionServlet.class);

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        JsonObject jsonResponse = new JsonObject();

        String action = request.getParameter("action");
        String targetPath = request.getParameter("targetPath"); // The path to act upon
        
        ResourceResolver resolver = request.getResourceResolver();
        PageManager pageManager = resolver.adaptTo(PageManager.class);

        if (pageManager == null) {
            sendError(response, jsonResponse, "Could not acquire PageManager.", 500);
            return;
        }

        try {
            if ("CREATE".equalsIgnoreCase(action)) {
                String parentPath = request.getParameter("parentPath");
                String pageName = request.getParameter("pageName");
                String templatePath = request.getParameter("templatePath");
                String pageTitle = request.getParameter("pageTitle");

                Page newPage = pageManager.create(parentPath, pageName, templatePath, pageTitle);
                resolver.commit();
                
                jsonResponse.addProperty("status", "success");
                jsonResponse.addProperty("message", "Successfully created page: " + newPage.getPath());

            } else if ("DELETE".equalsIgnoreCase(action)) {
                Page targetPage = pageManager.getPage(targetPath);
                if (targetPage != null) {
                    pageManager.delete(targetPage, false);
                    resolver.commit();
                    jsonResponse.addProperty("status", "success");
                    jsonResponse.addProperty("message", "Successfully deleted page.");
                } else {
                    sendError(response, jsonResponse, "Page not found at path: " + targetPath, 404);
                    return;
                }

            } else if ("COPY".equalsIgnoreCase(action)) {
                String destinationPath = request.getParameter("destinationPath");
                Page targetPage = pageManager.getPage(targetPath);
                
                if (targetPage != null) {
                    // The destination parameter must be the absolute path of the NEW page, not just the parent folder.
                    String fullDestination = destinationPath.endsWith("/") ? destinationPath + targetPage.getName() : destinationPath + "/" + targetPage.getName();
                    // Setting resolveConflict to true automatically handles naming collisions!
                    Page copiedPage = pageManager.copy(targetPage, fullDestination, null, true, false);
                    resolver.commit();
                    jsonResponse.addProperty("status", "success");
                    jsonResponse.addProperty("message", "Successfully copied page to: " + copiedPage.getPath());
                } else {
                    sendError(response, jsonResponse, "Source page not found.", 404);
                    return;
                }

            } else if ("MOVE".equalsIgnoreCase(action)) {
                String destinationPath = request.getParameter("destinationPath");
                Page targetPage = pageManager.getPage(targetPath);
                
                if (targetPage != null) {
                    // Construct the absolute path for the new page
                    String fullDestination = destinationPath.endsWith("/") ? destinationPath + targetPage.getName() : destinationPath + "/" + targetPage.getName();
                    // Set resolveConflict to true to avoid "already exists" errors
                    Page movedPage = pageManager.move(targetPage, fullDestination, null, true, false, null);
                    resolver.commit();
                    jsonResponse.addProperty("status", "success");
                    jsonResponse.addProperty("message", "Successfully moved page to: " + movedPage.getPath());
                } else {
                    sendError(response, jsonResponse, "Source page not found.", 404);
                    return;
                }
                
            } else {
                sendError(response, jsonResponse, "Invalid action specified.", 400);
                return;
            }

            response.setStatus(200);
            response.getWriter().write(jsonResponse.toString());

        } catch (WCMException | org.apache.sling.api.resource.PersistenceException e) {
            log.error("PageManager Action failed", e);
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
