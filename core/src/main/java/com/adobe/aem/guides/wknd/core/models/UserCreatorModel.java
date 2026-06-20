package com.adobe.aem.guides.wknd.core.models;

import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Model(
    adaptables = SlingHttpServletRequest.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class UserCreatorModel {

    private static final Logger log = LoggerFactory.getLogger(UserCreatorModel.class);

    @OSGiService
    private QueryBuilder queryBuilder;

    @SlingObject
    private ResourceResolver resourceResolver;

    private List<String> groupNames = new ArrayList<>();

    @PostConstruct
    protected void init() {
        log.info("Fetching AEM Groups for UserCreator component...");

        Map<String, String> map = new HashMap<>();
        map.put("path", "/home/groups");
        map.put("type", "rep:Group");
        map.put("p.limit", "-1"); // Fetch all groups
        map.put("orderby", "@rep:principalName");
        map.put("orderby.sort", "asc");

        Session session = resourceResolver.adaptTo(Session.class);
        if (session != null) {
            Query query = queryBuilder.createQuery(PredicateGroup.create(map), session);
            SearchResult result = query.getResult();

            for (Hit hit : result.getHits()) {
                try {
                    // Extract the exact group name (rep:principalName)
                    String groupName = hit.getProperties().get("rep:principalName", String.class);
                    if (groupName != null) {
                        groupNames.add(groupName);
                    }
                } catch (RepositoryException e) {
                    log.error("Failed to read group properties", e);
                }
            }
        } else {
            log.error("Could not adapt ResourceResolver to JCR Session.");
        }
    }

    public List<String> getGroupNames() {
        return groupNames;
    }
}
