package com.adobe.aem.guides.wknd.core.services.impl;

import com.adobe.aem.guides.wknd.core.services.UserManagementDemoService;
import org.apache.jackrabbit.api.JackrabbitSession;
import org.apache.jackrabbit.api.security.user.Authorizable;
import org.apache.jackrabbit.api.security.user.Group;
import org.apache.jackrabbit.api.security.user.User;
import org.apache.jackrabbit.api.security.user.UserManager;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Service demonstrating the usage of the Jackrabbit UserManager API.
 */
@Component(service = UserManagementDemoService.class)
public class UserManagementDemoServiceImpl implements UserManagementDemoService {

    private static final Logger log = LoggerFactory.getLogger(UserManagementDemoServiceImpl.class);

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    public String getUserDetails(String userId) {
        StringBuilder result = new StringBuilder();
        
        // Use a service user mapped subsystem to get a ResourceResolver
        // "wknd-service" is a standard subsystem name we assume exists in the project.
        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "wknd-service");

        try (ResourceResolver resolver = resolverFactory.getServiceResourceResolver(param)) {
            
            // 1. Adapt the Session to the UserManager
            // You must use the raw Jackrabbit JCR Session to access the UserManager
            Session session = resolver.adaptTo(Session.class);
            
            if (session instanceof JackrabbitSession) {
                UserManager userManager = ((JackrabbitSession) session).getUserManager();
                
                // 2. Fetch the Authorizable by ID
                Authorizable authorizable = userManager.getAuthorizable(userId);
                
                if (authorizable == null) {
                    return "Authorizable with ID '" + userId + "' does not exist.";
                }

                result.append("Authorizable ID: ").append(authorizable.getID()).append("\n");
                result.append("Is a Group? ").append(authorizable.isGroup()).append("\n");

                // 3. Process User-specific data
                if (!authorizable.isGroup()) {
                    User user = (User) authorizable;
                    result.append("Is Admin? ").append(user.isAdmin()).append("\n");
                    result.append("Is System User? ").append(user.isSystemUser()).append("\n");
                    
                    // Fetch properties from the profile node (if they exist)
                    if (authorizable.hasProperty("profile/email")) {
                        String email = authorizable.getProperty("profile/email")[0].getString();
                        result.append("Email: ").append(email).append("\n");
                    }
                }

                // 4. Iterate over Group Memberships
                result.append("\nGroup Memberships:\n");
                Iterator<Group> groups = authorizable.memberOf();
                while (groups.hasNext()) {
                    Group group = groups.next();
                    result.append("- ").append(group.getID()).append("\n");
                }
            }

        } catch (LoginException e) {
            log.error("Cannot get service resource resolver for wknd-service", e);
            return "Error: Could not authenticate service user (ensure 'wknd-service' is mapped).";
        } catch (RepositoryException e) {
            log.error("JCR Error accessing UserManager", e);
            return "Error: " + e.getMessage();
        }

        return result.toString();
    }
}
