// ForumSocket.java
package com.coms3090.musicmingle.discussion;

import java.io.IOException;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import com.coms3090.musicmingle.Segregation.UserBlock;
import com.coms3090.musicmingle.Segregation.UserBlockRepository;
import com.coms3090.musicmingle.Segregation.UserReport;
import com.coms3090.musicmingle.Segregation.UserReportRepository;
import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.UserInfo;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import com.fasterxml.jackson.databind.ObjectMapper;


import com.coms3090.musicmingle.discussion.ForumCategory;
import com.coms3090.musicmingle.discussion.ForumCategoryRepository;
import com.coms3090.musicmingle.discussion.ForumThread;
import com.coms3090.musicmingle.discussion.ForumThreadRepository;
import com.coms3090.musicmingle.discussion.ForumPost;
import com.coms3090.musicmingle.discussion.ForumPostRepository;
import com.coms3090.musicmingle.Signups.UserInfoRepository;

@Controller
@ServerEndpoint(value = "/forum/{username}")
public class ForumSocket {

    private static ForumThreadRepository threadRepo;
    private static ForumPostRepository postRepo;
    private static ForumCategoryRepository categoryRepo;
    private static ObjectMapper objectMapper = new ObjectMapper();

    private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static Map<String, Session> usernameSessionMap = new Hashtable<>();
    private static UserInfoRepository userInfoRepository;
    private static UserBlockRepository userBlockRepository;
    private static UserReportRepository userReportRepository;

    private final Logger logger = LoggerFactory.getLogger(ForumSocket.class);

    @Autowired
    public void setRepositories(ForumThreadRepository threadRepo,
                                ForumPostRepository postRepo,
                                ForumCategoryRepository categoryRepo) {
        ForumSocket.threadRepo = threadRepo;
        ForumSocket.postRepo = postRepo;
        ForumSocket.categoryRepo = categoryRepo;
    }
    @Autowired
    public void setModerationRepositories(UserInfoRepository userInfoRepo,
                                          UserBlockRepository userBlockRepo,
                                          UserReportRepository userReportRepo) {
        ForumSocket.userInfoRepository = userInfoRepo;
        ForumSocket.userBlockRepository = userBlockRepo;
        ForumSocket.userReportRepository = userReportRepo;
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        logger.info("Forum WebSocket connection opened for: " + username);

        // Store user connection
        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);

        // Send initial forum data (categories list)
        sendForumCategories(session);
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        logger.info("Received forum message: " + message);
        String username = sessionUsernameMap.get(session);

        try {
            // Parse the message as JSON
            ForumMessage forumMessage = objectMapper.readValue(message, ForumMessage.class);

            // Handle different types of messages
            switch (forumMessage.getType()) {
                case "GET_THREADS":
                    handleGetThreads(session, forumMessage);
                    break;
                case "GET_POSTS":
                    handleGetPosts(session, forumMessage);
                    break;
                case "NEW_THREAD":
                    handleNewThread(username, forumMessage);
                    break;
                case "NEW_POST":
                    handleNewPost(username, forumMessage);
                    break;
                case "DELETE_POST":
                    handleDeletePost(username, forumMessage);
                    break;
                case "EDIT_POST":
                    handleEditPost(username, forumMessage);
                    break;
                default:
                    logger.warn("Unknown message type: " + forumMessage.getType());
            }
        } catch (Exception e) {
            logger.error("Error processing message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleGetThreads(Session session, ForumMessage message) throws IOException {
        Long categoryId = Long.parseLong(message.getData().get("categoryId"));

        // Fetch threads for the category
        List<ForumThread> threads = threadRepo.findByCategoryId(categoryId);

        // Convert to DTOs to avoid lazy loading issues
        List<ForumThreadDTO> threadDTOs = threads.stream()
                .map(ForumThreadDTO::fromEntityMinimal)
                .collect(Collectors.toList());

        // Send threads data to client
        ForumMessage response = new ForumMessage();
        response.setType("THREADS_DATA");
        response.getData().put("categoryId", categoryId.toString());
        response.getData().put("threads", objectMapper.writeValueAsString(threadDTOs));

        session.getBasicRemote().sendText(objectMapper.writeValueAsString(response));
    }

    private void handleGetPosts(Session session, ForumMessage message) throws IOException {
        Long threadId = Long.parseLong(message.getData().get("threadId"));
        String requestingUsername = sessionUsernameMap.get(session);

        // Fetch thread posts
        List<ForumPost> allPosts = postRepo.findByThreadId(threadId);

        // Filter out posts from blocked users
        UserInfo requester = userInfoRepository.findByUsername(requestingUsername);
        List<UserBlock> blocks = userBlockRepository.findByBlocker(requester);
        Set<String> blockedUsernames = blocks.stream()
                .map(block -> block.getBlocked().getUsername().toLowerCase())
                .collect(Collectors.toSet());

        List<ForumPostDTO> visiblePosts = allPosts.stream()
                .filter(post -> !blockedUsernames.contains(post.getPostedBy().toLowerCase()))
                .map(ForumPostDTO::fromEntity)
                .collect(Collectors.toList());

        // Send posts data to client
        ForumMessage response = new ForumMessage();
        response.setType("POSTS_DATA");
        response.getData().put("threadId", threadId.toString());
        response.getData().put("posts", objectMapper.writeValueAsString(visiblePosts));

        session.getBasicRemote().sendText(objectMapper.writeValueAsString(response));
    }

    private void handleNewThread(String username, ForumMessage message) throws IOException {
        Long categoryId = Long.parseLong(message.getData().get("categoryId"));
        String title = message.getData().get("title");
        String content = message.getData().get("content");

        // Create new thread and initial post
        ForumCategory category = categoryRepo.findById(categoryId).orElse(null);
        if (category != null) {
            ForumThread thread = new ForumThread();
            thread.setTitle(title);
            thread.setCategory(category);
            thread.setCreatedBy(username);
            thread = threadRepo.save(thread);

            // Create initial post
            ForumPost post = new ForumPost();
            post.setThread(thread);
            post.setContent(content);
            post.setPostedBy(username);
            postRepo.save(post);

            // Broadcast to all connected users
            broadcastThreadUpdate(thread);
        }
    }

    private void handleNewPost(String username, ForumMessage message) throws IOException {
        Long threadId = Long.parseLong(message.getData().get("threadId"));
        String content = message.getData().get("content");

        // Create new post
        ForumThread thread = threadRepo.findById(threadId).orElse(null);
        if (thread != null) {
            ForumPost post = new ForumPost();
            post.setThread(thread);
            post.setContent(content);
            post.setPostedBy(username);
            post = postRepo.save(post);

            // Broadcast to all connected users
            broadcastPostUpdate(post);
        }
    }

    private void sendForumCategories(Session session) throws IOException {
        // Convert entities to DTOs to avoid lazy loading issues
        List<ForumCategoryDTO> categoryDTOs = categoryRepo.findAll().stream()
                .map(ForumCategoryDTO::fromEntity)
                .collect(Collectors.toList());

        ForumMessage message = new ForumMessage();
        message.setType("CATEGORIES_DATA");
        message.getData().put("categories", objectMapper.writeValueAsString(categoryDTOs));

        session.getBasicRemote().sendText(objectMapper.writeValueAsString(message));
    }

    private void broadcastThreadUpdate(ForumThread thread) throws IOException {
        ForumThreadDTO threadDTO = ForumThreadDTO.fromEntityMinimal(thread);

        ForumMessage message = new ForumMessage();
        message.setType("NEW_THREAD_CREATED");
        message.getData().put("categoryId", thread.getCategory().getId().toString());
        message.getData().put("thread", objectMapper.writeValueAsString(threadDTO));

        String messageJson = objectMapper.writeValueAsString(message);
        for (Session session : sessionUsernameMap.keySet()) {
            session.getBasicRemote().sendText(messageJson);
        }
    }

    private void broadcastPostUpdate(ForumPost post) throws IOException {
        ForumPostDTO postDTO = ForumPostDTO.fromEntity(post);

        ForumMessage message = new ForumMessage();
        message.setType("NEW_POST_CREATED");
        message.getData().put("threadId", post.getThread().getId().toString());
        message.getData().put("post", objectMapper.writeValueAsString(postDTO));

        String messageJson = objectMapper.writeValueAsString(message);
        for (Session session : sessionUsernameMap.keySet()) {
            session.getBasicRemote().sendText(messageJson);
        }
    }

    private void handleEditPost(String username, ForumMessage message) throws IOException {
        Long postId = Long.parseLong(message.getData().get("postId"));
        String newContent = message.getData().get("content");

        // Fetch the post to check if the user is authorized to edit it
        ForumPost post = postRepo.findById(postId).orElse(null);

        if (post != null) {
            // Only allow the original poster to edit their own posts
            if (post.getPostedBy().equals(username)) {
                // Update the post content
                post.setContent(newContent);
                post = postRepo.save(post);

                // Convert to DTO and broadcast the edit to all connected users
                ForumPostDTO postDTO = ForumPostDTO.fromEntity(post);

                ForumMessage editMessage = new ForumMessage();
                editMessage.setType("POST_EDITED");
                editMessage.getData().put("threadId", post.getThread().getId().toString());
                editMessage.getData().put("post", objectMapper.writeValueAsString(postDTO));

                String messageJson = objectMapper.writeValueAsString(editMessage);
                for (Session session : sessionUsernameMap.keySet()) {
                    session.getBasicRemote().sendText(messageJson);
                }
            } else {
                // Send an error message if the user is not authorized
                Session userSession = usernameSessionMap.get(username);
                if (userSession != null) {
                    ForumMessage errorMessage = new ForumMessage();
                    errorMessage.setType("ERROR");
                    errorMessage.getData().put("message", "You are not authorized to edit this post");

                    userSession.getBasicRemote().sendText(objectMapper.writeValueAsString(errorMessage));
                }
            }
        } else {
            // Send an error message if the post doesn't exist
            Session userSession = usernameSessionMap.get(username);
            if (userSession != null) {
                ForumMessage errorMessage = new ForumMessage();
                errorMessage.setType("ERROR");
                errorMessage.getData().put("message", "Post not found");

                userSession.getBasicRemote().sendText(objectMapper.writeValueAsString(errorMessage));
            }
        }
    }

    private void handleDeletePost(String username, ForumMessage message) throws IOException {
        Long postId = Long.parseLong(message.getData().get("postId"));

        // Fetch the post to check if the user is authorized to delete it
        ForumPost post = postRepo.findById(postId).orElse(null);

        if (post != null) {
            // Only allow the original poster or perhaps admins to delete
            if (post.getPostedBy().equals(username)) {
                // Get the thread ID before deleting for broadcast
                Long threadId = post.getThread().getId();

                // Delete the post
                postRepo.deleteById(postId);

                // Broadcast the deletion to all connected users
                ForumMessage deleteMessage = new ForumMessage();
                deleteMessage.setType("POST_DELETED");
                deleteMessage.getData().put("threadId", threadId.toString());
                deleteMessage.getData().put("postId", postId.toString());

                String messageJson = objectMapper.writeValueAsString(deleteMessage);
                for (Session session : sessionUsernameMap.keySet()) {
                    session.getBasicRemote().sendText(messageJson);
                }
            } else {
                // Send an error message if the user is not authorized
                Session userSession = usernameSessionMap.get(username);
                if (userSession != null) {
                    ForumMessage errorMessage = new ForumMessage();
                    errorMessage.setType("ERROR");
                    errorMessage.getData().put("message", "You are not authorized to delete this post");

                    userSession.getBasicRemote().sendText(objectMapper.writeValueAsString(errorMessage));
                }
            }
        } else {
            // Send an error message if the post doesn't exist
            Session userSession = usernameSessionMap.get(username);
            if (userSession != null) {
                ForumMessage errorMessage = new ForumMessage();
                errorMessage.setType("ERROR");
                errorMessage.getData().put("message", "Post not found");

                userSession.getBasicRemote().sendText(objectMapper.writeValueAsString(errorMessage));
            }
        }
    }

    @OnClose
    public void onClose(Session session) {
        String username = sessionUsernameMap.get(session);
        logger.info("Forum WebSocket connection closed for: " + username);

        // Remove user connection
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        logger.error("Forum WebSocket error: " + throwable.getMessage());
        throwable.printStackTrace();
    }
}