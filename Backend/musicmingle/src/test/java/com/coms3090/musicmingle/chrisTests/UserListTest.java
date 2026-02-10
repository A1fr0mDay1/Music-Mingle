package com.coms3090.musicmingle.chrisTests;

import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.albums.AlbumInfo;
import com.coms3090.musicmingle.albums.AlbumRepository;
import com.coms3090.musicmingle.albums.trackList.Song;
import com.coms3090.musicmingle.albums.trackList.SongRepository;
import com.coms3090.musicmingle.lists.*;
import com.coms3090.musicmingle.reviews.Review;
import com.coms3090.musicmingle.reviews.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserListTest {

    @InjectMocks
    private UserListController userListController;

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private UserInfoRepository userInfoRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private SongRepository songRepository;

    @Mock
    private AttributedContainerRepository attributedContainerRepository;

    @Mock
    private UserListRepository userListRepository;

    private UserInfo testUser;
    private AlbumInfo testAlbum;
    private Song testSong;
    private Review testReview;
    private UserList testList;
    private AttributedContainer testContainer;

    @BeforeEach
    public void setup() {
        testUser = new UserInfo();
        testUser.setUsername("testuser");

        testAlbum = new AlbumInfo();
        testAlbum.setId(1L);

        testSong = new Song();
        testSong.setId(1L);

        testReview = new Review();
        testReview.setId(1L);

        testList = new UserList(testUser, "MyList", null, "desc");
        testList.setId(1L);
        testList.setContents(new ArrayList<>());

        testContainer = new AttributedContainer();
        testContainer.setId(1L);
        testContainer.setAttribution("favorite");
        testContainer.setAttributionType(AttributionType.ALBUM);
        testContainer.setAlbumInfo(testAlbum);
        testContainer.setMaster(testList);
    }

    @Test
    public void testCreateListSuccess() {
        when(userInfoRepository.existsByUsername("testuser")).thenReturn(true);
        when(userListRepository.existsByUserUsernameAndTitle("testuser", "MyList")).thenReturn(false);
        when(userListRepository.save(any(UserList.class))).thenReturn(testList);

        UserListRequest req = new UserListRequest(testUser, "MyList", "desc");
        UserList result = userListController.createList(req);

        assertNotNull(result);
        assertEquals("testuser", result.getUser().getUsername());
        assertEquals("MyList", result.getListTitle());
    }

    @Test
    public void testCreateListFailureUserNotExist() {
        when(userInfoRepository.existsByUsername("testuser")).thenReturn(false);

        UserListRequest req = new UserListRequest(testUser, "MyList", "desc");
        UserList result = userListController.createList(req);

        assertNull(result);
    }

    @Test
    public void testCreateListFailureDuplicateTitle() {
        when(userInfoRepository.existsByUsername("testuser")).thenReturn(true);
        when(userListRepository.existsByUserUsernameAndTitle("testuser", "MyList")).thenReturn(true);

        UserListRequest req = new UserListRequest(testUser, "MyList", "desc");
        UserList result = userListController.createList(req);

        assertNull(result);
    }

    @Test
    public void testGetAllListsOfUser() {
        when(userListRepository.findByUserUsername("testuser")).thenReturn(List.of(testList));
        List<UserList> result = userListController.getAllListsOfUser("testuser");
        assertEquals(1, result.size());
        assertEquals(testList, result.get(0));
    }

    @Test
    public void testGetListViaIDExists() {
        when(userListRepository.existsById(1L)).thenReturn(true);
        when(userListRepository.findByListId(1L)).thenReturn(testList);

        UserList result = userListController.getListViaID(1L);
        assertNotNull(result);
        assertEquals("MyList", result.getListTitle());
    }

    @Test
    public void testGetListViaIDNotExists() {
        when(userListRepository.existsById(1L)).thenReturn(false);
        UserList result = userListController.getListViaID(1L);
        assertNull(result);
    }

    @Test
    public void testEditListUpdatesTitleAndDesc() {
        when(userListRepository.existsByListId(1L)).thenReturn(true);
        when(userListRepository.findByListId(1L)).thenReturn(testList);

        UserListRequest req = new UserListRequest(testUser, "NewTitle", "UpdatedDesc");

        UserList result = userListController.editList(req, 1L);
        assertEquals("NewTitle", result.getListTitle());
        assertEquals("UpdatedDesc", result.getListDescription());
    }

    @Test
    public void testAddItemAlbumSuccess() {
        when(userListRepository.existsByListId(1L)).thenReturn(true);
        when(userListRepository.findByListId(1L)).thenReturn(testList);
        when(albumRepository.existsById(1L)).thenReturn(true);
        when(userListRepository.save(any(UserList.class))).thenReturn(testList);

        UserList result = userListController.addItem(testContainer, 1L);
        assertEquals(1, result.getContents().size());
    }

    @Test
    public void testAddItemFailsMissingAttribution() {
        testContainer.setAttributionType(AttributionType.REVIEW);
        testContainer.setReview(testReview);  // set only if attributionType is REVIEW

        when(userListRepository.existsByListId(1L)).thenReturn(true);
        when(userListRepository.findByListId(1L)).thenReturn(testList);
        when(reviewRepository.existsByReviewId(1L)).thenReturn(false);

        UserList result = userListController.addItem(testContainer, 1L);
        assertNull(result);
    }

    @Test
    public void testChangeAttributionFailsNotFound() {
        ChangeAttributedContainerRequest req = new ChangeAttributedContainerRequest(testContainer, testContainer);

        when(userListRepository.existsByListId(1L)).thenReturn(true);
        when(userListRepository.findByListId(1L)).thenReturn(testList);

        UserList result = userListController.changeAttribution(req, 1L);
        assertNull(result);
    }

    @Test
    public void testRemoveItemSuccess() {
        testList.setContents(new ArrayList<>(List.of(testContainer)));

        when(userListRepository.existsByListId(1L)).thenReturn(true);
        when(userListRepository.findByListId(1L)).thenReturn(testList);

        UserList result = userListController.removeItem(testContainer, 1L);
        assertTrue(result.getContents().isEmpty());
    }

    @Test
    public void testDeleteListSuccess() {
        testList.setContents(new ArrayList<>(List.of(testContainer)));

        when(userListRepository.existsByListId(1L)).thenReturn(true);
        when(userListRepository.findByListId(1L)).thenReturn(testList);

        String result = userListController.deleteList(1L);
        assertEquals("List deleted", result);
    }

    @Test
    public void testDeleteListFailureNotExists() {
        when(userListRepository.existsByListId(1L)).thenReturn(false);
        String result = userListController.deleteList(1L);
        assertEquals("Error: List does not exist", result);
    }
}
