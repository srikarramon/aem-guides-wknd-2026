package com.adobe.aem.guides.wknd.core.models;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Model(adaptables = SlingHttpServletRequest.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class HtlDemoModel {

    @ValueMapValue
    private String title;

    @ValueMapValue
    private boolean showContent;

    @ValueMapValue
    @Default(values = "h2")
    private String headingType;

    @ValueMapValue
    @Default(values = "/content/wknd/us/en.html")
    private String url;

    private List<Employee> employees;

    private String unsafeHtml;

    @PostConstruct
    protected void init() {
        // Initialize an unsafe string to demonstrate Context-Aware Escaping
        this.unsafeHtml = "<script>alert('XSS Attack!');</script><p>If you see this without an alert, HTL escaping worked!</p>";

        // Initialize a list of employees for data-sly-list and data-sly-repeat demos
        employees = new ArrayList<>();
        employees.add(new Employee("E001", "John Doe", "Engineering"));
        employees.add(new Employee("E002", "Jane Smith", "Marketing"));
        employees.add(new Employee("E003", "Mike Johnson", "Sales"));
    }

    public String getTitle() {
        return title;
    }

    public boolean isShowContent() {
        return showContent;
    }

    public String getHeadingType() {
        return headingType;
    }

    public String getUrl() {
        return url;
    }

    public List<Employee> getEmployees() {
        return employees;
    }

    public String getUnsafeHtml() {
        return unsafeHtml;
    }

    // Inner class representing an Employee DTO
    public static class Employee {
        private String id;
        private String name;
        private String department;

        public Employee(String id, String name, String department) {
            this.id = id;
            this.name = name;
            this.department = department;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getDepartment() { return department; }
    }
}
