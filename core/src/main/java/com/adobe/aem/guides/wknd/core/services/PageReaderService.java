package com.adobe.aem.guides.wknd.core.services;

import java.util.List;

/**
 * Service to read child pages under a given path.
 */
public interface PageReaderService {
    
    /**
     * Gets the titles of all child pages under the specified parent path.
     *
     * @param parentPath the repository path to read
     * @return a list of page titles
     */
    List<String> getChildPageTitles(String parentPath);
}
