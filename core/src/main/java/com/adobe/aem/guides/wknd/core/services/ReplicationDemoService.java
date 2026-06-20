package com.adobe.aem.guides.wknd.core.services;

public interface ReplicationDemoService {
    /**
     * Programmatically publishes a specific path.
     */
    boolean publishPage(String path);

    /**
     * Programmatically unpublishes a specific path.
     */
    boolean unpublishPage(String path);
}
