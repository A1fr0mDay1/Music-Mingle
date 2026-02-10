package com.coms3090.musicmingle.johnTests;

import com.coms3090.musicmingle.discussion.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

public class ForumSystemTest {

    @Mock
    private ForumCategoryRepository categoryRepo;

    @Mock
    private ForumThreadRepository threadRepo;

    @Mock
    private ForumPostRepository postRepo;

    @InjectMocks
    private ForumCategoryController categoryController;

    @InjectMocks
    private ForumThreadController threadController;

    @InjectMocks
    private ForumPostController postController;

    private ForumCategory testCategory;
    private ForumThread testThread;
    private ForumPost testPost;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);

        // Setup test category
        testCategory = new ForumCategory();
        testCategory.setId(1L);
        testCategory.setName("Test Category");
        testCategory.setDescription("Test Description");

        // Setup test thread
        testThread = new ForumThread();
        testThread.setId(1L);
        testThread.setTitle("Test Thread");
        testThread.setCategory(testCategory);
        testThread.setCreatedBy("testUser");
        testThread.setCreatedAt(new Date());

        // Setup test post
        testPost = new ForumPost();
        testPost.setId(1L);
        testPost.setThread(testThread);
        testPost.setContent("Test Content");
        testPost.setPostedBy("testUser");
        testPost.setPostedAt(new Date());

        // Add test thread to category
        List<ForumThread> threads = new ArrayList<>();
        threads.add(testThread);
        testCategory.setThreads(threads);

        // Add test post to thread
        List<ForumPost> posts = new ArrayList<>();
        posts.add(testPost);
        testThread.setPosts(posts);
    }

    // *** CATEGORY TESTS ***

    @Test
    public void testGetAllCategories() {
        // Setup
        List<ForumCategory> categories = new ArrayList<>();
        categories.add(testCategory);
        when(categoryRepo.findAll()).thenReturn(categories);

        // Execute
        List<ForumCategory> result = categoryController.getAllCategories();

        // Verify
        assertEquals(1, result.size());
        assertEquals("Test Category", result.get(0).getName());
        verify(categoryRepo, times(1)).findAll();
    }

    @Test
    public void testGetCategoryById() {
        // Setup
        when(categoryRepo.findById(1L)).thenReturn(Optional.of(testCategory));

        // Execute
        ResponseEntity<ForumCategory> response = categoryController.getCategoryById(1L);

        // Verify
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Test Category", response.getBody().getName());
    }

    @Test
    public void testGetCategoryByIdNotFound() {
        // Setup
        when(categoryRepo.findById(999L)).thenReturn(Optional.empty());

        // Execute
        ResponseEntity<ForumCategory> response = categoryController.getCategoryById(999L);

        // Verify
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testCreateCategory() {
        // Setup
        when(categoryRepo.save(any(ForumCategory.class))).thenReturn(testCategory);

        // Execute
        ForumCategory result = categoryController.createCategory(testCategory);

        // Verify
        assertEquals("Test Category", result.getName());
        verify(categoryRepo, times(1)).save(any(ForumCategory.class));
    }

    @Test
    public void testUpdateCategory() {
        // Setup
        ForumCategory updatedCategory = new ForumCategory();
        updatedCategory.setName("Updated Category");
        updatedCategory.setDescription("Updated Description");

        when(categoryRepo.findById(1L)).thenReturn(Optional.of(testCategory));
        when(categoryRepo.save(any(ForumCategory.class))).thenAnswer(i -> i.getArguments()[0]);

        // Execute
        ResponseEntity<ForumCategory> response = categoryController.updateCategory(1L, updatedCategory);

        // Verify
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Updated Category", response.getBody().getName());
        assertEquals("Updated Description", response.getBody().getDescription());
    }

    @Test
    public void testDeleteCategory() {
        // Setup
        when(categoryRepo.existsById(1L)).thenReturn(true);
        doNothing().when(categoryRepo).deleteById(1L);

        // Execute
        ResponseEntity<Void> response = categoryController.deleteCategory(1L);

        // Verify
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(categoryRepo, times(1)).deleteById(1L);
    }

    // *** THREAD TESTS ***

    @Test
    public void testGetAllThreads() {
        // Setup
        List<ForumThread> threads = new ArrayList<>();
        threads.add(testThread);
        when(threadRepo.findAll()).thenReturn(threads);

        // Execute
        List<ForumThread> result = threadController.getAllThreads();

        // Verify
        assertEquals(1, result.size());
        assertEquals("Test Thread", result.get(0).getTitle());
    }

    @Test
    public void testGetThreadsByCategory() {
        // Setup
        List<ForumThread> threads = new ArrayList<>();
        threads.add(testThread);
        when(threadRepo.findByCategoryId(1L)).thenReturn(threads);

        // Execute
        List<ForumThread> result = threadController.getThreadsByCategory(1L);

        // Verify
        assertEquals(1, result.size());
        assertEquals("Test Thread", result.get(0).getTitle());
    }

    @Test
    public void testGetThreadById() {
        // Setup
        when(threadRepo.findById(1L)).thenReturn(Optional.of(testThread));

        // Execute
        ResponseEntity<ForumThread> response = threadController.getThreadById(1L);

        // Verify
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Test Thread", response.getBody().getTitle());
    }

    @Test
    public void testCreateThread() {
        // Setup
        when(threadRepo.save(any(ForumThread.class))).thenReturn(testThread);

        // Execute
        ForumThread result = threadController.createThread(testThread);

        // Verify
        assertEquals("Test Thread", result.getTitle());
        verify(threadRepo, times(1)).save(any(ForumThread.class));
    }

    @Test
    public void testUpdateThread() {
        // Setup
        ForumThread updatedThread = new ForumThread();
        updatedThread.setTitle("Updated Thread");

        when(threadRepo.findById(1L)).thenReturn(Optional.of(testThread));
        when(threadRepo.save(any(ForumThread.class))).thenAnswer(i -> i.getArguments()[0]);

        // Execute
        ResponseEntity<ForumThread> response = threadController.updateThread(1L, updatedThread);

        // Verify
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Updated Thread", response.getBody().getTitle());
    }

    @Test
    public void testDeleteThread() {
        // Setup
        when(threadRepo.existsById(1L)).thenReturn(true);
        doNothing().when(threadRepo).deleteById(1L);

        // Execute
        ResponseEntity<Void> response = threadController.deleteThread(1L);

        // Verify
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(threadRepo, times(1)).deleteById(1L);
    }

    // *** POST TESTS ***

    @Test
    public void testGetAllPosts() {
        // Setup
        List<ForumPost> posts = new ArrayList<>();
        posts.add(testPost);
        when(postRepo.findAll()).thenReturn(posts);

        // Execute
        List<ForumPost> result = postController.getAllPosts();

        // Verify
        assertEquals(1, result.size());
        assertEquals("Test Content", result.get(0).getContent());
    }

    @Test
    public void testGetPostsByThread() {
        // Setup
        List<ForumPost> posts = new ArrayList<>();
        posts.add(testPost);
        when(postRepo.findByThreadId(1L)).thenReturn(posts);

        // Execute
        List<ForumPost> result = postController.getPostsByThread(1L);

        // Verify
        assertEquals(1, result.size());
        assertEquals("Test Content", result.get(0).getContent());
    }

    @Test
    public void testGetPostById() {
        // Setup
        when(postRepo.findById(1L)).thenReturn(Optional.of(testPost));

        // Execute
        ResponseEntity<ForumPost> response = postController.getPostById(1L);

        // Verify
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Test Content", response.getBody().getContent());
    }

    @Test
    public void testCreatePost() {
        // Setup
        when(postRepo.save(any(ForumPost.class))).thenReturn(testPost);

        // Execute
        ForumPost result = postController.createPost(testPost);

        // Verify
        assertEquals("Test Content", result.getContent());
        verify(postRepo, times(1)).save(any(ForumPost.class));
    }

    @Test
    public void testUpdatePost() {
        // Setup
        ForumPost updatedPost = new ForumPost();
        updatedPost.setContent("Updated Content");

        when(postRepo.findById(1L)).thenReturn(Optional.of(testPost));
        when(postRepo.save(any(ForumPost.class))).thenAnswer(i -> i.getArguments()[0]);

        // Execute
        ResponseEntity<ForumPost> response = postController.updatePost(1L, updatedPost);

        // Verify
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Updated Content", response.getBody().getContent());
    }

    @Test
    public void testDeletePost() {
        // Setup
        when(postRepo.existsById(1L)).thenReturn(true);
        doNothing().when(postRepo).deleteById(1L);

        // Execute
        ResponseEntity<Void> response = postController.deletePost(1L);

        // Verify
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(postRepo, times(1)).deleteById(1L);
    }

    // *** DTO TESTS ***

    @Test
    public void testForumCategoryDTO() {
        // Test fromEntity method
        ForumCategoryDTO dto = ForumCategoryDTO.fromEntity(testCategory);

        assertEquals(1L, dto.getId());
        assertEquals("Test Category", dto.getName());
        assertEquals("Test Description", dto.getDescription());

        // Test fromEntityWithThreads method
        ForumCategoryDTO dtoWithThreads = ForumCategoryDTO.fromEntityWithThreads(testCategory);

        assertEquals(1L, dtoWithThreads.getId());
        assertEquals("Test Category", dtoWithThreads.getName());
        assertEquals(1, dtoWithThreads.getThreads().size());
        assertEquals("Test Thread", dtoWithThreads.getThreads().get(0).getTitle());
    }

    @Test
    public void testForumThreadDTO() {
        // Test fromEntityMinimal method
        ForumThreadDTO dto = ForumThreadDTO.fromEntityMinimal(testThread);

        assertEquals(1L, dto.getId());
        assertEquals("Test Thread", dto.getTitle());
        assertEquals(1L, dto.getCategoryId());
        assertEquals("Test Category", dto.getCategoryName());

        // Test fromEntityWithPosts method
        ForumThreadDTO dtoWithPosts = ForumThreadDTO.fromEntityWithPosts(testThread);

        assertEquals(1L, dtoWithPosts.getId());
        assertEquals("Test Thread", dtoWithPosts.getTitle());
        assertEquals(1, dtoWithPosts.getPosts().size());
        assertEquals("Test Content", dtoWithPosts.getPosts().get(0).getContent());
    }

    @Test
    public void testForumPostDTO() {
        // Test fromEntity method
        ForumPostDTO dto = ForumPostDTO.fromEntity(testPost);

        assertEquals(1L, dto.getId());
        assertEquals(1L, dto.getThreadId());
        assertEquals("Test Content", dto.getContent());
        assertEquals("testUser", dto.getPostedBy());
    }

    // *** Forum Message Test ***

    @Test
    public void testForumMessage() {
        ForumMessage message = new ForumMessage();
        message.setType("TEST_TYPE");

        assertEquals("TEST_TYPE", message.getType());

        // Test data map
        message.getData().put("key1", "value1");
        message.getData().put("key2", "value2");

        assertEquals("value1", message.getData().get("key1"));
        assertEquals("value2", message.getData().get("key2"));
    }
}