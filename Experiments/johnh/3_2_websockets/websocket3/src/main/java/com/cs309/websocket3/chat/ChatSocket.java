package com.cs309.websocket3.chat;

import java.io.IOException;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller      // this is needed for this to be an endpoint to springboot
@ServerEndpoint(value = "/chat/{username}")  // this is Websocket url
public class ChatSocket {

  // cannot autowire static directly (instead we do it by the below
  // method
	private static MessageRepository msgRepo; 

	/*
   * Grabs the MessageRepository singleton from the Spring Application
   * Context.  This works because of the @Controller annotation on this
   * class and because the variable is declared as static.
   * There are other ways to set this. However, this approach is
   * easiest.
	 */
	@Autowired
	public void setMessageRepository(MessageRepository repo) {
		msgRepo = repo;  // we are setting the static variable
	}

	// Store all socket session and their corresponding username.
	private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
	private static Map<String, Session> usernameSessionMap = new Hashtable<>();

	private final Logger logger = LoggerFactory.getLogger(ChatSocket.class);

	@OnOpen
	public void onOpen(Session session, @PathParam("username") String username) 
      throws IOException {

		logger.info("Entered into Open");

    // store connecting user information
		sessionUsernameMap.put(session, username);
		usernameSessionMap.put(username, session);

		//Send chat history to the newly connected user
		sendMessageToPArticularUser(username, getChatHistory());
		
    // broadcast that new user joined
		String message = "User:" + username + " has Joined the Chat";
		broadcast(message);
	}


	@OnMessage
	public void onMessage(Session session, String message) throws IOException {
		logger.info("Entered into Message: Got Message:" + message);
		String username = sessionUsernameMap.get(session);

		// Check if this is a read receipt notification
		if (message.startsWith("#READ#")) {
			handleReadReceipt(username, message.substring(6));
			return;
		}

		// Direct message handling
		if (message.startsWith("@")) {
			String destUsername = message.split(" ")[0].substring(1);
			String messageContent = message.substring(destUsername.length() + 2);

			// Create and save the message with DM info
			Message msg = new Message(username, messageContent);
			msg.setDirectMessage(true);
			msg.setRecipient(destUsername);
			msgRepo.save(msg);

			// Send the message to recipient and sender
			sendMessageToPArticularUser(destUsername, "[DM] " + username + ": " + messageContent, msg.getId());
			sendMessageToPArticularUser(username, "[DM] " + username + ": " + messageContent, null);
		}
		else { // broadcast
			broadcast(username + ": " + message);

			// Save the broadcast message
			msgRepo.save(new Message(username, message));
		}
	}

	// Add this new method to handle read receipts
	private void handleReadReceipt(String username, String messageIdStr) {
		try {
			Long messageId = Long.parseLong(messageIdStr);
			msgRepo.findById(messageId).ifPresent(message -> {
				message.setRead(true);
				msgRepo.save(message);

				// Notify the original sender that their message was read
				String originalSender = message.getUserName();
				if (usernameSessionMap.containsKey(originalSender)) {
					try {
						String readNotification = "#READ_CONFIRM#" + messageId;
						usernameSessionMap.get(originalSender).getBasicRemote().sendText(readNotification);
					} catch (IOException e) {
						logger.error("Error sending read receipt: " + e.getMessage());
					}
				}
			});
		} catch (NumberFormatException e) {
			logger.error("Invalid message ID format for read receipt");
		}
	}

	// Update this method to include message ID for direct messages
	private void sendMessageToPArticularUser(String username, String message, Long messageId) {
		try {
			if (usernameSessionMap.containsKey(username)) {
				String messageToSend = message;
				if (messageId != null) {
					messageToSend = message + "#MSG_ID#" + messageId;
				}
				usernameSessionMap.get(username).getBasicRemote().sendText(messageToSend);
			}
		} catch (IOException e) {
			logger.info("Exception: " + e.getMessage());
			e.printStackTrace();
		}
	}


	@OnClose
	public void onClose(Session session) throws IOException {
		logger.info("Entered into Close");

    // remove the user connection information
		String username = sessionUsernameMap.get(session);
		sessionUsernameMap.remove(session);
		usernameSessionMap.remove(username);

    // broadcase that the user disconnected
		String message = username + " disconnected";
		broadcast(message);
	}


	@OnError
	public void onError(Session session, Throwable throwable) {
		// Do error handling here
		logger.info("Entered into Error");
		throwable.printStackTrace();
	}


	private void sendMessageToPArticularUser(String username, String message) {
		try {
			usernameSessionMap.get(username).getBasicRemote().sendText(message);
		} 
    catch (IOException e) {
			logger.info("Exception: " + e.getMessage().toString());
			e.printStackTrace();
		}
	}


	private void broadcast(String message) {
		sessionUsernameMap.forEach((session, username) -> {
			try {
				session.getBasicRemote().sendText(message);
			} 
      catch (IOException e) {
				logger.info("Exception: " + e.getMessage().toString());
				e.printStackTrace();
			}

		});

	}
	

  // Gets the Chat history from the repository
	private String getChatHistory() {
		List<Message> messages = msgRepo.findAll();
    
    // convert the list to a string
		StringBuilder sb = new StringBuilder();
		if(messages != null && messages.size() != 0) {
			for (Message message : messages) {
				sb.append(message.getUserName() + ": " + message.getContent() + "\n");
			}
		}
		return sb.toString();
	}

} // end of Class
