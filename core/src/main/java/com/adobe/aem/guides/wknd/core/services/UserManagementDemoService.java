package com.adobe.aem.guides.wknd.core.services;

public interface UserManagementDemoService {
    
    /**
     * Extracts details for a given user ID.
     * @param userId The ID of the user (e.g., "admin")
     * @return A formatted string detailing the user's profile and group memberships.
     */
    String getUserDetails(String userId);
}
