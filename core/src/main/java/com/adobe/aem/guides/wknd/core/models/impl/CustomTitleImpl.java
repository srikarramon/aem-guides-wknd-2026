package com.adobe.aem.guides.wknd.core.models.impl;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Via;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.apache.sling.models.annotations.via.ResourceSuperType;

import com.adobe.aem.guides.wknd.core.models.CustomTitle;
import com.adobe.cq.wcm.core.components.models.Title;

@Model(
    adaptables = SlingHttpServletRequest.class,
    adapters = { CustomTitle.class, Title.class },
    resourceType = CustomTitleImpl.RESOURCE_TYPE,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class CustomTitleImpl implements CustomTitle {

    protected static final String RESOURCE_TYPE = "wknd/components/customtitle";

    // 1. The Magic happens here! We use @Self and @Via(type = ResourceSuperType.class)
    // This tells Sling Models to instantiate the standard Core Component Title model
    // and inject it into this variable. We "delegate" all standard work to it.
    @Self
    @Via(type = ResourceSuperType.class)
    private Title delegate;

    // 2. We inject our own custom field directly from the JCR properties.
    @ValueMapValue
    private String subtitle;

    // 3. We implement our custom method.
    @Override
    public String getSubtitle() {
        return subtitle;
    }

    // 4. We implement all standard methods from the Core Title interface by simply 
    // passing the call to the delegate object. We don't have to rewrite any logic!
    @Override
    public String getText() {
        return delegate != null ? delegate.getText() : null;
    }

    @Override
    public String getType() {
        return delegate != null ? delegate.getType() : null;
    }

    @Override
    public String getLinkURL() {
        return delegate != null ? delegate.getLinkURL() : null;
    }

    @Override
    public boolean isLinkDisabled() {
        return delegate != null ? delegate.isLinkDisabled() : false;
    }
    
    @Override
    public String getId() {
        return delegate != null ? delegate.getId() : null;
    }

    // Optional ExportedType for JSON serialization
    @Override
    public String getExportedType() {
        return RESOURCE_TYPE;
    }
}
