package com.adobe.aem.guides.wknd.core.services.impl;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "WKND Logger Employee Data Exporter Configuration", description = "OSGi Configuration for the Logger Exporter")
public @interface LoggerExporterConfig {

    @AttributeDefinition(name = "Log Prefix", description = "Prefix to use when logging employee data")
    String logPrefix() default "[Employee Debug]";
}
