package com.adobe.aem.guides.wknd.core.models;

import java.util.List;

/**
 * Represents the Employee Profile AEM Component.
 */
public interface EmployeeProfile {

    /**
     * @return the employee name.
     */
    String getEmployeeName();

    /**
     * @return the designation.
     */
    String getDesignation();

    /**
     * @return the description.
     */
    String getDescription();

    /**
     * @return the path to the profile image.
     */
    String getProfileImage();

    /**
     * @return a list of skills.
     */
    List<String> getSkills();

    /**
     * @return the LinkedIn URL.
     */
    String getLinkedinUrl();

    /**
     * @return true if the contact button should be shown, false otherwise.
     */
    boolean isShowContactButton();

    /**
     * @return the selected theme.
     */
    String getTheme();
}
