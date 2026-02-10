package com.coms3090.musicmingle.websockets.chat;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/messages")
public class MessageController {

    @Autowired
    private MessageRepository messageRepo;

    @Operation(summary = "Get all messages", description = "Returns a list of all messages.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved messages")
    @GetMapping
    public List<Message> getAllMessages() {
        return messageRepo.findAll();
    }

    @Operation(summary = "Get a message by ID", description = "Returns a message by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Message found"),
            @ApiResponse(responseCode = "404", description = "Message not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Message> getMessageById(@Parameter(description = "Message ID") @PathVariable Long id) {
        return messageRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create a new message", description = "Creates and returns the created message.")
    @ApiResponse(responseCode = "201", description = "Message created successfully")
    @PostMapping
    public Message createMessage(@RequestBody(description = "Message object to create") @org.springframework.web.bind.annotation.RequestBody Message message) {
        return messageRepo.save(message);
    }

    @Operation(summary = "Update a message", description = "Updates an existing message.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Message updated successfully"),
            @ApiResponse(responseCode = "404", description = "Message not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Message> updateMessage(
            @Parameter(description = "Message ID") @PathVariable Long id,
            @RequestBody(description = "Updated message") @org.springframework.web.bind.annotation.RequestBody Message messageDetails) {

        return messageRepo.findById(id)
                .map(message -> {
                    message.setContent(messageDetails.getContent());
                    message.setRead(messageDetails.isRead());
                    message.setDirectMessage(messageDetails.isDirectMessage());
                    message.setRecipient(messageDetails.getRecipient());
                    return ResponseEntity.ok(messageRepo.save(message));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Partially update a message", description = "Updates specific fields of an existing message.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Message updated successfully"),
            @ApiResponse(responseCode = "404", description = "Message not found")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<Message> patchMessage(
            @Parameter(description = "Message ID") @PathVariable Long id,
            @RequestBody(description = "Message fields to update") @org.springframework.web.bind.annotation.RequestBody Message messageDetails) {

        return messageRepo.findById(id)
                .map(message -> {
                    if (messageDetails.getContent() != null) {
                        message.setContent(messageDetails.getContent());
                    }
                    // Only update read status if explicitly set in the request
                    if (messageDetails.isRead() != message.isRead()) {
                        message.setRead(messageDetails.isRead());
                    }
                    if (messageDetails.isDirectMessage() != message.isDirectMessage()) {
                        message.setDirectMessage(messageDetails.isDirectMessage());
                    }
                    if (messageDetails.getRecipient() != null) {
                        message.setRecipient(messageDetails.getRecipient());
                    }
                    return ResponseEntity.ok(messageRepo.save(message));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Delete a message", description = "Deletes a message by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Message deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Message not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMessage(@Parameter(description = "Message ID") @PathVariable Long id) {
        if (messageRepo.existsById(id)) {
            messageRepo.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Search Endpoints

    @Operation(summary = "Find unread messages for a recipient",
            description = "Returns all unread messages for a specific recipient.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved unread messages")
    @GetMapping("/search/findByRecipientAndReadFalse")
    public List<Message> findByRecipientAndReadFalse(
            @Parameter(description = "Recipient username") @RequestParam String recipient) {
        return messageRepo.findByRecipientAndReadFalse(recipient);
    }

    @Operation(summary = "Mark all messages as read for a user",
            description = "Updates all unread messages for a user to read status.")
    @ApiResponse(responseCode = "200", description = "Messages marked as read successfully")
    @GetMapping("/search/markAllAsReadForUser")
    public ResponseEntity<Void> markAllAsReadForUser(
            @Parameter(description = "Username") @RequestParam String username) {
        messageRepo.markAllAsReadForUser(username);
        return ResponseEntity.ok().build();
    }
}