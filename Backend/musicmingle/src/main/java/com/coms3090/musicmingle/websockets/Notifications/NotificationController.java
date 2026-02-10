package com.coms3090.musicmingle.websockets.Notifications;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
public class NotificationController {


    private static NotificationRepository notifRepository;

    @Autowired
    public void setNotifRepository(NotificationRepository repo){
        notifRepository = repo;
    }

    private static IntentRepository intentRepository;

    @Autowired
    public void setIntentRepository(IntentRepository repo){
        intentRepository = repo;
    }

    @Operation(summary = "Generate a notification", description = "Adds a notification to a user's notification queue.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification successfully added"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/notification")
    public Notification buildNotification(@Parameter(description = "Notification to be added") @RequestBody Notification notification){
        if(notification.getTimestamp() == null){
            notification.setTimestamp(new Date());
        }
        // Get the intent and ensure it's properly connected
        Intent intent = notification.getIntent();

        // Save the intent first explicitly
        Intent savedIntent = intentRepository.save(intent);

        // Set the saved intent back to notification
        notification.setIntent(savedIntent);

        // Make sure the bidirectional relationship is maintained
        savedIntent.setNotification(notification);

        // Now save the notification
        Notification savedNotification = notifRepository.save(notification);

        

        return savedNotification;
    }

}
