package com.adobe.aem.guides.wknd.core.models.impl;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import com.adobe.aem.guides.wknd.core.models.NewsModel;

@Model(
        adaptables = {SlingHttpServletRequest.class},
        adapters = {NewsModel.class},
        resourceType = {NewsModelImpl.RESOURCE_TYPE},
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class NewsModelImpl implements NewsModel {

    protected static final String RESOURCE_TYPE = "wknd/components/news";

    @ValueMapValue
    @Default(values = "business")
    private String searchQuery;

    @Override
    public String getSearchQuery() {
        return searchQuery;
    }
}
