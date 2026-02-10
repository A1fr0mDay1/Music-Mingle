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
@RequestMapping("/forumThreads")
public class ForumThreadController {

    @Autowired
    private ForumThreadRepository threadRepo;

    @Operation(summary = "Get all forum threads", description = "Returns a list of all forum threads.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved threads")
    @GetMapping
    public List<ForumThread> getAllThreads() {
        return threadRepo.findAll();
    }

    @Operation(summary = "Get threads by category", description = "Returns threads for a given category ID.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved threads")
    @GetMapping("/search/byCategory")
    public List<ForumThread> getThreadsByCategory(@Parameter(description = "Category ID") @RequestParam Long categoryId) {
        return threadRepo.findByCategoryId(categoryId);
    }

    @Operation(summary = "Find threads by category ID", description = "Returns threads belonging to a specific category.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved threads")
    @GetMapping("/search/findByCategoryId")
    public List<ForumThread> findByCategoryId(@Parameter(description = "Category ID") @RequestParam Long categoryId) {
        return threadRepo.findByCategoryId(categoryId);
    }

    @Operation(summary = "Get a thread by ID", description = "Returns a specific thread by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thread found"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ForumThread> getThreadById(@Parameter(description = "Thread ID") @PathVariable Long id) {
        return threadRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create a new thread", description = "Creates a new forum thread.")
    @ApiResponse(responseCode = "201", description = "Thread created successfully")
    @PostMapping
    public ForumThread createThread(@RequestBody(description = "Thread to create") @org.springframework.web.bind.annotation.RequestBody ForumThread thread) {
        return threadRepo.save(thread);
    }

    @Operation(summary = "Update a thread", description = "Updates an existing forum thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thread updated successfully"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ForumThread> updateThread(
            @Parameter(description = "Thread ID") @PathVariable Long id,
            @RequestBody(description = "Updated thread") @org.springframework.web.bind.annotation.RequestBody ForumThread threadDetails) {
        return threadRepo.findById(id)
                .map(thread -> {
                    thread.setTitle(threadDetails.getTitle());
                    return ResponseEntity.ok(threadRepo.save(thread));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Partially update a thread", description = "Updates specific fields of an existing forum thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thread updated successfully"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<ForumThread> patchThread(
            @Parameter(description = "Thread ID") @PathVariable Long id,
            @RequestBody(description = "Thread fields to update") @org.springframework.web.bind.annotation.RequestBody ForumThread threadDetails) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Delete a thread", description = "Deletes a forum thread by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Thread deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteThread(@Parameter(description = "Thread ID") @PathVariable Long id) {
        if (threadRepo.existsById(id)) {
            threadRepo.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Auto-generated category relationship endpoints

    @Operation(summary = "Get category of a thread", description = "Returns the category that contains this thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category found"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @GetMapping("/{id}/category")
    public ResponseEntity<ForumCategory> getThreadCategory(@Parameter(description = "Thread ID") @PathVariable Long id) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Get specific category of a thread", description = "Returns a specific category relationship for a thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category found"),
            @ApiResponse(responseCode = "404", description = "Thread or category not found")
    })
    @GetMapping("/{id}/category/{propertyId}")
    public ResponseEntity<ForumCategory> getThreadCategoryProperty(
            @Parameter(description = "Thread ID") @PathVariable Long id,
            @Parameter(description = "Category ID") @PathVariable Long propertyId) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Set category for a thread", description = "Associates a category with a thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category set successfully"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @PutMapping("/{id}/category")
    public ResponseEntity<Void> setCategoryForThread(
            @Parameter(description = "Thread ID") @PathVariable Long id,
            @RequestBody(description = "Category to set") @org.springframework.web.bind.annotation.RequestBody ForumCategory category) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Update category of a thread", description = "Updates the category relationship for a thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category updated successfully"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @PatchMapping("/{id}/category")
    public ResponseEntity<Void> patchCategoryForThread(
            @Parameter(description = "Thread ID") @PathVariable Long id,
            @RequestBody(description = "Category fields to update") @org.springframework.web.bind.annotation.RequestBody ForumCategory category) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Remove category from a thread", description = "Removes the category association from a thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Category removed successfully"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @DeleteMapping("/{id}/category")
    public ResponseEntity<Void> deleteCategoryFromThread(@Parameter(description = "Thread ID") @PathVariable Long id) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Remove specific category from a thread", description = "Removes a specific category association from a thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Category removed successfully"),
            @ApiResponse(responseCode = "404", description = "Thread or category not found")
    })
    @DeleteMapping("/{id}/category/{propertyId}")
    public ResponseEntity<Void> deleteSpecificCategoryFromThread(
            @Parameter(description = "Thread ID") @PathVariable Long id,
            @Parameter(description = "Category ID") @PathVariable Long propertyId) {
        // Implementation handled by Spring Data REST
        return null;
    }

    // Auto-generated posts relationship endpoints

    @Operation(summary = "Get posts of a thread", description = "Returns all posts belonging to this thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Posts found"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @GetMapping("/{id}/posts")
    public ResponseEntity<List<ForumPost>> getThreadPosts(@Parameter(description = "Thread ID") @PathVariable Long id) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Get specific post in a thread", description = "Returns a specific post within a thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Post found"),
            @ApiResponse(responseCode = "404", description = "Thread or post not found")
    })
    @GetMapping("/{id}/posts/{propertyId}")
    public ResponseEntity<ForumPost> getThreadPost(
            @Parameter(description = "Thread ID") @PathVariable Long id,
            @Parameter(description = "Post ID") @PathVariable Long propertyId) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Set posts for a thread", description = "Associates multiple posts with a thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Posts set successfully"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @PutMapping("/{id}/posts")
    public ResponseEntity<Void> setPostsForThread(
            @Parameter(description = "Thread ID") @PathVariable Long id,
            @RequestBody(description = "Posts to set") @org.springframework.web.bind.annotation.RequestBody List<ForumPost> posts) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Update posts in a thread", description = "Updates the posts associated with a thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Posts updated successfully"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @PatchMapping("/{id}/posts")
    public ResponseEntity<Void> patchPostsForThread(
            @Parameter(description = "Thread ID") @PathVariable Long id,
            @RequestBody(description = "Posts to update") @org.springframework.web.bind.annotation.RequestBody List<ForumPost> posts) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Remove all posts from a thread", description = "Removes all post associations from a thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Posts removed successfully"),
            @ApiResponse(responseCode = "404", description = "Thread not found")
    })
    @DeleteMapping("/{id}/posts")
    public ResponseEntity<Void> deleteAllPostsFromThread(@Parameter(description = "Thread ID") @PathVariable Long id) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Remove specific post from a thread", description = "Removes a specific post association from a thread.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Post removed successfully"),
            @ApiResponse(responseCode = "404", description = "Thread or post not found")
    })
    @DeleteMapping("/{id}/posts/{propertyId}")
    public ResponseEntity<Void> deletePostFromThread(
            @Parameter(description = "Thread ID") @PathVariable Long id,
            @Parameter(description = "Post ID") @PathVariable Long propertyId) {
        // Implementation handled by Spring Data REST
        return null;
    }
}