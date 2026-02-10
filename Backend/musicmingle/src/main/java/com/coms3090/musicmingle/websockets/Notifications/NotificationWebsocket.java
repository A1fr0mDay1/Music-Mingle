package com.coms3090.musicmingle.websockets.Notifications;


import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.*;

@Controller
@ServerEndpoint(value = "/notification/{username}")
public class NotificationWebsocket {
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

    private static Map<Session, String> sessionUsernameMap = new Hashtable<Session, String>();
    private static Map<String, Session> usernameSessionMap = new Hashtable<String, Session>();

    private final Logger logger = LoggerFactory.getLogger(NotificationWebsocket.class);

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        logger.info("Entered into Open");
        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);
        this.iterateNotifications(username);
    }

    @OnClose
    public void onClose(Session session) throws IOException{
        this.logger.info("Entered into Close");
        String username = (String)sessionUsernameMap.get(session);
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);
    }

//    @OnMessage
//    public void processNotification(Session session, Notification notification) throws IOException{
//        if(notifRepository.existsById(notification.getId())){
//            notifRepository.getById(notification.getId()).setIsSent(true);
//        }
//        else{
//            notifRepository.save(notification);
//        }
//    }

    @OnMessage
    public void processNotification(Session session, String text) throws IOException{
        Notification notification = buildNotification(text);
        if(notifRepository.existsById(notification.getId())){
            notification.setIsSent(true);
        }
        else{
            notifRepository.save(notification);
        }
    }


    @OnError
    public void onError(Session session, Throwable throwable) {
        this.logger.info("Entered into Error");
        throwable.printStackTrace();
    }


    public void queueNotification(String title, String content, URL image_url, String username, Long id1, Long id2, String field1, String field2, Intent.Action action){
        Intent intent = new Intent(id1, id2, field1, field2, action);
        Notification notification = new Notification(title, content, image_url, intent, username);
        notifRepository.save(notification);
    }

    public void queueNotification(Notification notification){
        notifRepository.save(notification);
    }



    private void iterateNotifications(String username){
        ArrayList<Notification> notificationList = notifRepository.findByUsername(username);
//        while(!notificationList.isEmpty()){
//            System.out.println(notificationList.get(0));
//            if(!notificationList.get(0).getIsSent()){
//
//                pushParticular(notificationList.get(0));
//                Intent intent = notificationList.get(0).getIntent();
//                intent = intentRepository.save(intent);
//                String title = notificationList.get(0).getTitle();
//                String content = notificationList.get(0).getContent();
//                URL imageURL = notificationList.get(0).getImageURL();
//
//                Date timestamp = notificationList.get(0).getTimestamp();
//
//
//                Notification newNotif = new Notification(title, content, imageURL, intent, timestamp, username);
//                newNotif.setIsSent(true);
//
//                notifRepository.save(newNotif);
//            }
//            notificationList.remove(0);
//        }
        for (Notification notification : notificationList) {
            if (!notification.getIsSent()) {
                // Push the notification to the user
                pushParticular(notification);

                // Update the existing notification instead of creating a new one
                notification.setIsSent(true);
                notifRepository.save(notification);
            }
        }
    }

    private void pushParticular(Notification notif){
        try{
            ((Session)usernameSessionMap.get(notif.getUsername())).getBasicRemote().sendText(buildMessage(notif));
//            ((Session)usernameSessionMap.get(notif.getUsername())).getBasicRemote().sendObject(notif);
        } catch (IOException e){
        //(IOException | EncodeException e){
            this.logger.info("Exception: " + e.getMessage().toString());
            e.printStackTrace();
        }
    }

    private void pushGlobal(Notification notif){
        sessionUsernameMap.forEach((session, username) -> {
            try {
                session.getBasicRemote().sendText(buildMessage(notif));
                //session.getBasicRemote().sendObject(notif);

            } catch (IOException e){
            //catch (IOException | EncodeException e) {
                this.logger.info("Exception: " + e.getMessage().toString());
                e.printStackTrace();
            }
        });
    }

    public String buildMessage(Notification notification){
        String build = "{\n";
        build = build + "\"id\" : \"" + notification.getId() + "\",\n";
        build = build + "\"title\" : \"" + notification.getTitle() + "\",\n";
        build = build + "\"content\" : \"" + notification.getContent() + "\",\n";
        build = build + "\"imageURL\" : \"" + notification.getImageURL() + "\",\n";
        build = build + "\"timestamp\" : \"" + notification.getTimestamp().toString() + "\",\n";
        build = build + "\"isSent\" : \"" + notification.getIsSent() + "\",\n";
        build = build + "\"username\" : \"" + notification.getUsername() + "\",\n";
        build = build + "\"intent\" : {\n";
        build = build + "\"id\" : \"" + notification.getIntent().getId() + "\",\n";
        build = build + "\"id1\" : \"" + notification.getIntent().getId1() + "\",\n";
        build = build + "\"id2\" : \"" + notification.getIntent().getId2() + "\",\n";
        build = build + "\"field1\" : \"" + notification.getIntent().getField1() + "\",\n";
        build = build + "\"field2\" : \"" + notification.getIntent().getField2() + "\",\n";
        build = build + "\"action\" : \"" + notification.getIntent().getAction() + "\",\n";
        build = build + "}\n}";
        return build;


    }

    public Notification buildNotification(String text) {
//        Notification build = new Notification();
//        Scanner scan = new Scanner(text);
//        scan.useDelimiter("\"");
//        scan.next(); scan.next(); scan.next(); //three scans to get to the last part of a JSON field
//        build.setTitle(scan.next()); //get the goods
//        scan.next(); scan.next(); scan.next();
//        build.setContent(scan.next());
//        scan.next(); scan.next(); scan.next();
//        try {
//            build.setImageURL(new URL(scan.next()));
//        } catch (MalformedURLException e){}
//        scan.next(); scan.next(); scan.next();
//        build.setTimestamp(new Date());
//        scan.next(); scan.next(); scan.next();
//        build.setIsSent(scan.next().equalsIgnoreCase("true"));
//        scan.next(); scan.next(); scan.next();
//        build.setUsername(scan.next());
//        scan.next(); scan.next(); //puts us past "intent"
//        scan.next(); scan.next(); scan.next(); // now puts us back in the flow of scanning properly
//        Intent builtIntent = new Intent();
//        builtIntent.setId(scan.nextLong());
//        scan.next(); scan.next(); scan.next();
//        builtIntent.setId1(scan.nextLong());
//        scan.next(); scan.next(); scan.next();
//        builtIntent.setId2(scan.nextLong());
//        scan.next(); scan.next(); scan.next();
//        builtIntent.setField1(scan.next());
//        scan.next(); scan.next(); scan.next();
//        builtIntent.setField2(scan.next());
//        scan.next(); scan.next(); scan.next();
//        builtIntent.setAction(Intent.Action.valueOf(scan.next()));
//        build.setIntent(builtIntent);
//        return build;
        Notification build = new Notification();
        Scanner scan = new Scanner(text);
        scan.useDelimiter("\"");

        scan.next(); scan.next(); scan.next();
        String notifIdStr = scan.next();
        build.setId(Long.parseLong(notifIdStr));

        // Skip to title
        scan.next(); scan.next(); scan.next();
        build.setTitle(scan.next());

        // Skip to content
        scan.next(); scan.next(); scan.next();
        build.setContent(scan.next());

        // Skip to imageURL
        scan.next(); scan.next(); scan.next();
        try {
            build.setImageURL(new URL(scan.next()));
        } catch (MalformedURLException e) {}

        // Skip to timestamp
        scan.next(); scan.next(); scan.next();
        build.setTimestamp(new Date());

        // Skip to isSent
        scan.next(); scan.next(); scan.next();
        build.setIsSent(scan.next().equalsIgnoreCase("true"));

        // Skip to username
        scan.next(); scan.next(); scan.next();
        build.setUsername(scan.next());

        // Skip to intent
        scan.next(); scan.next(); scan.next();

        // Create intent
        Intent builtIntent = new Intent();


        // We need to get the string value first, then parse it manually
        scan.next(); scan.next(); scan.next();
        String idStr = scan.next();
        //System.out.println("id: " +  idStr + "\nparsed: " + Long.parseLong(idStr));
        builtIntent.setId(Long.parseLong(idStr));

        // Parse id1
        scan.next(); scan.next(); scan.next();
        String id1Str = scan.next();
        builtIntent.setId1(Long.parseLong(id1Str));

        // Parse id2
        scan.next(); scan.next(); scan.next();
        String id2Str = scan.next();
        builtIntent.setId2(Long.parseLong(id2Str));

        // Parse field1
        scan.next(); scan.next(); scan.next();
        builtIntent.setField1(scan.next());

        // Parse field2
        scan.next(); scan.next(); scan.next();
        builtIntent.setField2(scan.next());

        // Parse action
        scan.next(); scan.next(); scan.next();
        builtIntent.setAction(Intent.Action.valueOf(scan.next()));

        build.setIntent(builtIntent);
        scan.close();

        return build;
    }

}