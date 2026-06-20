package com.adobe.aem.guides.wknd.core.servlets;

import com.google.gson.JsonObject;
import org.apache.jackrabbit.api.JackrabbitSession;
import org.apache.jackrabbit.api.security.user.Authorizable;
import org.apache.jackrabbit.api.security.user.Group;
import org.apache.jackrabbit.api.security.user.User;
import org.apache.jackrabbit.api.security.user.UserManager;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;
import javax.servlet.Servlet;
import java.io.IOException;

@Component(
    service = Servlet.class,
    property = {
        "sling.servlet.methods=POST",
        "sling.servlet.paths=/bin/wknd/create-user"
    }
)
public class UserCreationServlet extends SlingAllMethodsServlet {

    private static final Logger log = LoggerFactory.getLogger(UserCreationServlet.class);

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        JsonObject jsonResponse = new JsonObject();

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String groupName = request.getParameter("groupName");

        if (username == null || username.isEmpty() || password == null || password.isEmpty() || groupName == null || groupName.isEmpty()) {
            jsonResponse.addProperty("status", "error");
            jsonResponse.addProperty("message", "Missing required parameters.");
            response.setStatus(400);
            response.getWriter().write(jsonResponse.toString());
            return;
        }

        try {
            // Using the current request's session to ensure strict security enforcement.
            Session session = request.getResourceResolver().adaptTo(Session.class);
            if (session instanceof JackrabbitSession) {
                UserManager userManager = ((JackrabbitSession) session).getUserManager();

                // 1. Check if user already exists
                Authorizable existingUser = userManager.getAuthorizable(username);
                if (existingUser != null) {
                    jsonResponse.addProperty("status", "error");
                    jsonResponse.addProperty("message", "User '" + username + "' already exists.");
                    response.setStatus(400);
                    response.getWriter().write(jsonResponse.toString());
                    return;
                }

                // 2. Fetch the target group
                Authorizable groupAuthorizable = userManager.getAuthorizable(groupName);
                if (groupAuthorizable == null || !groupAuthorizable.isGroup()) {
                    jsonResponse.addProperty("status", "error");
                    jsonResponse.addProperty("message", "Group '" + groupName + "' does not exist or is not a group.");
                    response.setStatus(400);
                    response.getWriter().write(jsonResponse.toString());
                    return;
                }
                Group group = (Group) groupAuthorizable;

                // 3. Create the standard User
                User newUser = userManager.createUser(username, password);

                // 4. Add User to the Group
                group.addMember(newUser);

                // 5. Commit changes to the JCR
                session.save();

                jsonResponse.addProperty("status", "success");
                jsonResponse.addProperty("message", "Successfully created user '" + username + "' and added to group '" + groupName + "'.");
                response.setStatus(200);

            } else {
                jsonResponse.addProperty("status", "error");
                jsonResponse.addProperty("message", "Could not acquire JackrabbitSession.");
                response.setStatus(500);
            }
        } catch (Exception e) {
            log.error("Error creating user programmatically", e);
            jsonResponse.addProperty("status", "error");
            jsonResponse.addProperty("message", "Server Error: " + e.getMessage());
            response.setStatus(500);
        }

        response.getWriter().write(jsonResponse.toString());
    }
}
