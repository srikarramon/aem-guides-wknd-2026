package com.adobe.aem.guides.wknd.core.models;

import com.adobe.cq.wcm.core.components.models.Title;
import org.osgi.annotation.versioning.ProviderType;

/**
 * Defines the {@code CustomTitle} Sling Model used for the custom title component.
 * It extends the Core Component's Title interface to inherit all standard methods,
 * and adds our new custom subtitle method.
 */
@ProviderType
public interface CustomTitle extends Title {

    /**
     * Gets the subtitle authored in the dialog.
     *
     * @return the subtitle string
     */
    String getSubtitle();
}
