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
@RequestMapping("/forumCategories")
public class ForumCategoryController {

    @Autowired
    private ForumCategoryRepository categoryRepo;

    @Operation(summary = "Get all forum categories", description = "Returns a list of all forum categories.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved categories")
    @GetMapping
    public List<ForumCategory> getAllCategories() {
        return categoryRepo.findAll();
    }

    @Operation(summary = "Get a specific category by ID", description = "Returns a forum category by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category found"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ForumCategory> getCategoryById(@Parameter(description = "Category ID") @PathVariable Long id) {
        return categoryRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create a new category", description = "Creates and returns the created category.")
    @ApiResponse(responseCode = "201", description = "Category created successfully")
    @PostMapping
    public ForumCategory createCategory(@RequestBody(description = "Category object to create") @org.springframework.web.bind.annotation.RequestBody ForumCategory category) {
        return categoryRepo.save(category);
    }

    @Operation(summary = "Update a category", description = "Updates an existing forum category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category updated successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ForumCategory> updateCategory(
            @Parameter(description = "Category ID") @PathVariable Long id,
            @RequestBody(description = "Updated category") @org.springframework.web.bind.annotation.RequestBody ForumCategory categoryDetails) {

        return categoryRepo.findById(id)
                .map(category -> {
                    category.setName(categoryDetails.getName());
                    category.setDescription(categoryDetails.getDescription());
                    return ResponseEntity.ok(categoryRepo.save(category));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Delete a category", description = "Deletes a category by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Category deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@Parameter(description = "Category ID") @PathVariable Long id) {
        if (categoryRepo.existsById(id)) {
            categoryRepo.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Auto-generated thread relationship endpoints

    @Operation(summary = "Get threads for a category", description = "Returns all threads belonging to a specific category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved threads"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    @GetMapping("/{id}/threads")
    public ResponseEntity<List<ForumThread>> getCategoryThreads(@Parameter(description = "Category ID") @PathVariable Long id) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Get a specific thread in a category", description = "Returns a specific thread within a category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Thread found"),
            @ApiResponse(responseCode = "404", description = "Category or thread not found")
    })
    @GetMapping("/{id}/threads/{propertyId}")
    public ResponseEntity<ForumThread> getCategoryThread(
            @Parameter(description = "Category ID") @PathVariable Long id,
            @Parameter(description = "Thread ID") @PathVariable Long propertyId) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Add threads to a category", description = "Associates multiple threads with a category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Threads added successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    @PutMapping("/{id}/threads")
    public ResponseEntity<Void> setThreadsForCategory(
            @Parameter(description = "Category ID") @PathVariable Long id,
            @RequestBody(description = "Thread IDs to set") @org.springframework.web.bind.annotation.RequestBody List<ForumThread> threads) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Update threads in a category", description = "Updates the threads associated with a category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Threads updated successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    @PatchMapping("/{id}/threads")
    public ResponseEntity<Void> updateThreadsForCategory(
            @Parameter(description = "Category ID") @PathVariable Long id,
            @RequestBody(description = "Thread IDs to update") @org.springframework.web.bind.annotation.RequestBody List<ForumThread> threads) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Delete all threads from a category", description = "Removes all thread associations from a category.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Threads removed successfully"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    @DeleteMapping("/{id}/threads")
    public ResponseEntity<Void> deleteAllThreadsFromCategory(@Parameter(description = "Category ID") @PathVariable Long id) {
        // Implementation handled by Spring Data REST
        return null;
    }

    @Operation(summary = "Delete a specific thread from a category", description = "Removes a specific thread association from a category.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Thread removed successfully"),
            @ApiResponse(responseCode = "404", description = "Category or thread not found")
    })
    @DeleteMapping("/{id}/threads/{propertyId}")
    public ResponseEntity<Void> deleteThreadFromCategory(
            @Parameter(description = "Category ID") @PathVariable Long id,
            @Parameter(description = "Thread ID") @PathVariable Long propertyId) {
        // Implementation handled by Spring Data REST
        return null;
    }
}