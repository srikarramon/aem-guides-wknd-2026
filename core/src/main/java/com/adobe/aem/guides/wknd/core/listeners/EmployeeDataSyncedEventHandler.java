package com.adobe.aem.guides.wknd.core.listeners;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(
    service = EventHandler.class,
    immediate = true,
    property = {
        EventConstants.EVENT_TOPIC + "=wknd/event/employee/synced"
    }
)
public class EmployeeDataSyncedEventHandler implements EventHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmployeeDataSyncedEventHandler.class);

    @Override
    public void handleEvent(Event event) {
        String payloadPath = (String) event.getProperty("payloadPath");
        String status = (String) event.getProperty("status");

        LOGGER.info("==================================================================");
        LOGGER.info(" [MOCK EMAIL SERVICE] Employee Data Synced Successfully! ");
        LOGGER.info(" Asset Path: {}", payloadPath);
        LOGGER.info(" Sync Status: {}", status);
        LOGGER.info(" Action: Mock Email sent to CRM Administrator.");
        LOGGER.info("==================================================================");
    }
}
