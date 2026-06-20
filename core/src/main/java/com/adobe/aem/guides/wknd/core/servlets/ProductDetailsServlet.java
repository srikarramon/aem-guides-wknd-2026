package com.adobe.aem.guides.wknd.core.servlets;

import java.io.IOException;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.propertytypes.ServiceDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.JsonObject;

@Component(service = { Servlet.class })
@SlingServletResourceTypes(
        resourceTypes = "wknd/components/productdetails",
        methods = "GET",
        selectors = "data",
        extensions = "json"
)
@ServiceDescription("WKND Product Details Resource-Bound Servlet")
public class ProductDetailsServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(ProductDetailsServlet.class);

    @Override
    protected void doGet(final SlingHttpServletRequest request,
            final SlingHttpServletResponse response) throws ServletException, IOException {

        try {
            Resource resource = request.getResource();
            ValueMap properties = resource.getValueMap();

            String pid = properties.get("pid", String.class);
            String pname = properties.get("pname", String.class);
            String pprice = properties.get("pprice", String.class);

            JsonObject json = new JsonObject();
            json.addProperty("pid", pid != null ? pid : "");
            json.addProperty("pname", pname != null ? pname : "");
            json.addProperty("pprice", pprice != null ? pprice : "");

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(json.toString());

        } catch (Exception e) {
            LOGGER.error("Error occurred while fetching product details: ", e);
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Internal Server Error\"}");
        }
    }
}
