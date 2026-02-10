package com.coms3090.musicmingle.discussion;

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
@RequestMapping("/forumPosts")
public class ForumPostController {

    @Autowired
    private ForumPostRepository postRepo;

    @Operation(summary = "Get all forum posts", description = "Returns a list of all forum posts.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved posts")
    @GetMapping
    public List<ForumPost> getAllPosts() {
        return postRepo.findAll();
    }

    @Operation(summary = "Get posts by thread", description = "Returns posts under a specific thread.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved posts")
    @GetMapping("/search/byThread")
    public List<ForumPost> getPostsByThread(@Parameter(description = "Thread ID") @RequestParam Long threadId) {
        return postRepo.findByThreadId(threadId);
    }

    @Operation(summary = "Find posts by thread ID", description = "Returns posts belonging to a specific thread.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved posts")
    @GetMapping("/search/findByThreadId")
    public List<ForumPost> findByThreadId(@Parameter(description = "Thread ID") @RequestParam Long threadId) {
        return postRepo.findByThreadId(threadId);
    }

    @Operation(summary = "Get a post by ID", description = "Returns a specific post by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Post found"),
            @ApiResponse(responseCode = "404", description = "Post not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ForumPost> getPostById(@Parameter(description = "Post ID") @PathVariable Long id) {
        return postRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create a new post", description = "Creates a new post inside a thread.")
    @ApiResponse(responseCode = "201", description = "Post created successfully")
    @PostMapping
    public ForumPost createPost(@RequestBody(description = "Post to create") @org.springframework.web.bind.annotation.RequestBody ForumPost post) {
        return postRepo.save(post);
    }

    @Operation(summary = "Update a post", description = "Updates an existing forum post.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Post updated successfully"),
            @ApiResponse(responseCode = "404", description = "Post not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ForumPost> updatePost(
            @Parameter(description = "Post ID") @PathVariable Long id,
            @RequestBody(description = "Updated post") @org.springframework.web.bind.annotation.RequestBody ForumPost postDetails) {
        return postRepo.findById(id)
                .map(post -> {
                    post.setContent(postDetails.getContent());
                    return ResponseEntity.ok(postRepo.save(post));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Partially update a post", description = "Updates specific fields of an existing forum post.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Post updated successfully"),
            @ApiResponse(responseCode = "404", description = "Post not found")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<ForumPost> patchPost(
            @Parameter(description = "Post ID") @PathVariable Long id,
            @RequestBody(description = "Post fields to update") @org.springframework.web.bind.annotation.RequestBody ForumPost postDetails) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Delete a post", description = "Deletes a post by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Post deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Post not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@Parameter(description = "Post ID") @PathVariable Long id) {
        if (postRepo.existsById(id)) {
            postRepo.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Auto-generated thread relationship endpoints

    @Operation(summary = "Get the thread of a post", description = "Returns the thread that contains this post.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thread found"),
            @ApiResponse(responseCode = "404", description = "Post not found")
    })
    @GetMapping("/{id}/thread")
    public ResponseEntity<ForumThread> getPostThread(@Parameter(description = "Post ID") @PathVariable Long id) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Get a specific thread of a post", description = "Returns a specific thread relationship for a post.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thread found"),
            @ApiResponse(responseCode = "404", description = "Post or thread not found")
    })
    @GetMapping("/{id}/thread/{propertyId}")
    public ResponseEntity<ForumThread> getPostThreadProperty(
            @Parameter(description = "Post ID") @PathVariable Long id,
            @Parameter(description = "Thread ID") @PathVariable Long propertyId) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Set thread for a post", description = "Associates a thread with a post.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thread set successfully"),
            @ApiResponse(responseCode = "404", description = "Post not found")
    })
    @PutMapping("/{id}/thread")
    public ResponseEntity<Void> setThreadForPost(
            @Parameter(description = "Post ID") @PathVariable Long id,
            @RequestBody(description = "Thread to set") @org.springframework.web.bind.annotation.RequestBody ForumThread thread) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Update thread of a post", description = "Updates the thread relationship for a post.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thread updated successfully"),
            @ApiResponse(responseCode = "404", description = "Post not found")
    })
    @PatchMapping("/{id}/thread")
    public ResponseEntity<Void> patchThreadForPost(
            @Parameter(description = "Post ID") @PathVariable Long id,
            @RequestBody(description = "Thread fields to update") @org.springframework.web.bind.annotation.RequestBody ForumThread thread) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Remove thread from a post", description = "Removes the thread association from a post.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Thread removed successfully"),
            @ApiResponse(responseCode = "404", description = "Post not found")
    })
    @DeleteMapping("/{id}/thread")
    public ResponseEntity<Void> deleteThreadFromPost(@Parameter(description = "Post ID") @PathVariable Long id) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Remove specific thread from a post", description = "Removes a specific thread association from a post.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Thread removed successfully"),
            @ApiResponse(responseCode = "404", description = "Post or thread not found")
    })
    @DeleteMapping("/{id}/thread/{propertyId}")
    public ResponseEntity<Void> deleteSpecificThreadFromPost(
            @Parameter(description = "Post ID") @PathVariable Long id,
            @Parameter(description = "Thread ID") @PathVariable Long propertyId) {
        // Implementation handled by Spring Data REST
        return null;
    }
}