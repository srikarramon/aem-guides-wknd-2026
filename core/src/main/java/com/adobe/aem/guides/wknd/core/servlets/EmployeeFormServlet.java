package com.adobe.aem.guides.wknd.core.servlets;

import java.io.IOException;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.propertytypes.ServiceDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.guides.wknd.core.services.EmployeeDataExporter;
import com.google.gson.JsonObject;

@Component(service = { Servlet.class })
@SlingServletPaths(
        value = "/bin/wknd/employeeform"
)
@ServiceDescription("WKND Employee Form POST Servlet")
public class EmployeeFormServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(EmployeeFormServlet.class);

    @Reference
    private EmployeeDataExporter dataExporter;

    private void sendError(SlingHttpServletResponse response, String message) throws IOException {
        response.setStatus(SlingHttpServletResponse.SC_BAD_REQUEST);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"success\": false, \"error\": \"" + message + "\"}");
    }

    @Override
    protected void doPost(final SlingHttpServletRequest request,
            final SlingHttpServletResponse response) throws ServletException, IOException {

        String employeeId = request.getParameter("employeeid");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String email = request.getParameter("email");
        String designation = request.getParameter("designation");

        if (employeeId == null || !employeeId.matches("^[0-9]+$")) {
            sendError(response, "Employee ID is required and must be numeric.");
            return;
        }
        if (firstName == null || !firstName.matches("^[A-Za-z]{2,}$")) {
            sendError(response, "First name is required, must contain only alphabets and be at least 2 characters.");
            return;
        }
        if (lastName == null || !lastName.matches("^[A-Za-z]{2,}$")) {
            sendError(response, "Last name is required, must contain only alphabets and be at least 2 characters.");
            return;
        }
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            sendError(response, "A valid email is required.");
            return;
        }
        if (designation == null || designation.trim().length() < 2 || !designation.matches("^[A-Za-z0-9\\s\\-\\.]+$")) {
            sendError(response, "Designation is required, must be at least 2 characters and contain valid characters.");
            return;
        }

        try {
            JsonObject json = new JsonObject();
            json.addProperty("employeeid", employeeId);
            json.addProperty("firstName", firstName != null ? firstName : "");
            json.addProperty("lastName", lastName != null ? lastName : "");
            json.addProperty("email", email != null ? email : "");
            json.addProperty("designation", designation != null ? designation : "");

            ResourceResolver resourceResolver = request.getResourceResolver();
            
            boolean success = dataExporter.export(json, resourceResolver);
            
            if (success) {
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write("{\"success\": true, \"message\": \"Employee data exported successfully\"}");
            } else {
                response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"error\": \"Failed to export data\"}");
            }

        } catch (Exception e) {
            LOGGER.error("Exception occurred while saving employee data: ", e);
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal Server Error\"}");
        }
    }
}
