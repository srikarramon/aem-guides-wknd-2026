package com.adobe.aem.guides.wknd.core.services.impl;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "WKND DAM Employee Data Exporter Configuration", description = "OSGi Configuration for the DAM Exporter")
public @interface DamExporterConfig {

    @AttributeDefinition(name = "DAM Path", description = "The path in the DAM to save the employee data")
    String damPath() default "/content/dam/employeedetailes";
}
