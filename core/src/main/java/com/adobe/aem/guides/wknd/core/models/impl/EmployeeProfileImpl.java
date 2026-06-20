package com.adobe.aem.guides.wknd.core.models.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.inject.Inject;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.apache.sling.models.factory.ModelFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.guides.wknd.core.models.EmployeeProfile;

@Model(
        adaptables = {SlingHttpServletRequest.class},
        adapters = {EmployeeProfile.class},
        resourceType = {EmployeeProfileImpl.RESOURCE_TYPE},
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class EmployeeProfileImpl implements EmployeeProfile {
    protected static final String RESOURCE_TYPE = "wknd/components/employeeprofile";
    
    private static final Logger LOGGER = LoggerFactory.getLogger(EmployeeProfileImpl.class);

    @ValueMapValue
    private String employeeName;

    @ValueMapValue
    private String designation;

    @ValueMapValue
    private String description;

    @ValueMapValue
    private String profileImage;

    @ValueMapValue
    private List<String> skills;

    @ValueMapValue
    private String linkedinUrl;

    @Inject
    @Optional
    @Default(booleanValues = false)
    private boolean showContactButton;

    @ValueMapValue
    @Default(values = "light")
    private String theme;

    @SlingObject
    private ResourceResolver resourceResolver;

    @OSGiService
    private ModelFactory modelFactory;

    @PostConstruct
    protected void init() {
        LOGGER.debug("EmployeeProfileImpl initialized for employee: {}", employeeName);
        if (skills == null) {
            skills = Collections.emptyList();
        } else {
            // Ensure the list is safe to use and modifications don't affect the underlying array if any
            skills = new ArrayList<>(skills);
        }
    }

    @Override
    public String getEmployeeName() {
        return employeeName;
    }

    @Override
    public String getDesignation() {
        return designation;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getProfileImage() {
        return profileImage;
    }

    @Override
    public List<String> getSkills() {
        return skills;
    }

    @Override
    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    @Override
    public boolean isShowContactButton() {
        return showContactButton;
    }

    @Override
    public String getTheme() {
        return theme;
    }
}
