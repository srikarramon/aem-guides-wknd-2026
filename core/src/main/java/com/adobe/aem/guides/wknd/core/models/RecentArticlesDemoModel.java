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

/**
 * A Sling Model that demonstrates the usage of the QueryBuilder API.
 * It queries the JCR for the 5 most recently modified "Article" pages under the WKND site.
 */
@Model(
    adaptables = SlingHttpServletRequest.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class RecentArticlesDemoModel {

    private static final Logger log = LoggerFactory.getLogger(RecentArticlesDemoModel.class);

    // 1. Inject the AEM QueryBuilder OSGi Service
    @OSGiService
    private QueryBuilder queryBuilder;

    @SlingObject
    private ResourceResolver resourceResolver;

    private List<String> recentArticlePaths = new ArrayList<>();

    @PostConstruct
    protected void init() {
        log.info("Executing QueryBuilder search for recent articles...");

        // 2. Build the Query Predicates Map
        Map<String, String> predicateMap = new HashMap<>();
        
        // Target a specific path
        predicateMap.put("path", "/content/wknd/us/en");
        
        // We are looking for pages
        predicateMap.put("type", "cq:Page");
        
        // The page must have the article-page template
        predicateMap.put("property", "jcr:content/cq:template");
        predicateMap.put("property.value", "/conf/wknd/settings/wcm/templates/article-page");
        
        // Sort by last modified date, descending
        predicateMap.put("orderby", "@jcr:content/cq:lastModified");
        predicateMap.put("orderby.sort", "desc");
        
        // Limit results to 5
        predicateMap.put("p.limit", "5");

        // 3. Extract the JCR Session
        // QueryBuilder requires the raw Jackrabbit Session, not the Sling ResourceResolver
        Session session = resourceResolver.adaptTo(Session.class);
        
        if (session != null) {
            // 4. Create and Execute the Query
            Query query = queryBuilder.createQuery(PredicateGroup.create(predicateMap), session);
            SearchResult result = query.getResult();
            
            // 5. Iterate over the Hits
            for (Hit hit : result.getHits()) {
                try {
                    String path = hit.getPath();
                    recentArticlePaths.add(path);
                    log.info("Found recent article at: {}", path);
                } catch (RepositoryException e) {
                    log.error("Error reading hit from QueryBuilder search result", e);
                }
            }
        } else {
            log.error("Could not adapt ResourceResolver to JCR Session for QueryBuilder.");
        }
    }

    /**
     * @return A list of paths pointing to the most recent articles.
     */
    public List<String> getRecentArticlePaths() {
        return recentArticlePaths;
    }
}
