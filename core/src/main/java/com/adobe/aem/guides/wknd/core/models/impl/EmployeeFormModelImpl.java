package com.adobe.aem.guides.wknd.core.models.impl;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import com.adobe.aem.guides.wknd.core.models.EmployeeFormModel;

@Model(
        adaptables = {SlingHttpServletRequest.class},
        adapters = {EmployeeFormModel.class},
        resourceType = {EmployeeFormModelImpl.RESOURCE_TYPE},
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class EmployeeFormModelImpl implements EmployeeFormModel {

    protected static final String RESOURCE_TYPE = "wknd/components/employeeform";

    @ValueMapValue
    @Default(values = "Employee Details Form")
    private String formTitle;

    @ValueMapValue
    @Default(values = "Submit")
    private String submitLabel;

    @ValueMapValue
    @Default(values = "Thank you! Your details have been saved successfully.")
    private String successMessage;

    @ValueMapValue
    private String redirectPath;

    @Override
    public String getFormTitle() {
        return formTitle;
    }

    @Override
    public String getSubmitLabel() {
        return submitLabel;
    }

    @Override
    public String getSuccessMessage() {
        return successMessage;
    }

    @Override
    public String getRedirectPath() {
        return redirectPath;
    }
}
