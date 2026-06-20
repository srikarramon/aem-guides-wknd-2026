package com.adobe.aem.guides.wknd.core.servlets;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.event.jobs.JobManager;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.apache.sling.servlets.annotations.SlingServletPaths;

import javax.servlet.Servlet;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Servlet that acts as a trigger for the Email Notification Job.
 * Hit this servlet via GET /bin/wknd/send-email?email=test@example.com
 */
@Component(service = Servlet.class)
@SlingServletPaths(value = "/bin/wknd/send-email")
public class EmailJobTriggerServlet extends SlingAllMethodsServlet {

    @Reference
    private JobManager jobManager;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        String recipient = request.getParameter("email");
        if (recipient == null || recipient.isEmpty()) {
            recipient = "default@example.com";
        }

        // 1. Prepare the payload data
        Map<String, Object> jobProperties = new HashMap<>();
        jobProperties.put("recipient", recipient);
        jobProperties.put("subject", "Welcome to WKND!");
        jobProperties.put("message", "Thank you for joining our platform. This email was sent asynchronously via a Sling Job!");

        // 2. Add the job to the JobManager queue using our specific topic
        // The JobManager will persist this in the JCR and trigger the appropriate Consumer
        jobManager.addJob("wknd/job/email/send", jobProperties);

        // 3. Immediately return a response to the user. They don't have to wait for the email to actually send!
        response.setContentType("text/plain");
        response.getWriter().write("Email Job has been successfully added to the queue for: " + recipient + "!\nCheck your AEM error.log to see the Job Consumer processing it.");
    }
}
