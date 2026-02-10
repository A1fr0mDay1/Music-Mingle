package com.coms3090.musicmingle.lists;

import org.apache.catalina.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserListRepository extends JpaRepository<UserList, Long> {
    public UserList findByListId(Long listId);

    public boolean existsByListId(Long listId);

    public void deleteByListId(Long listId);

    public List<UserList> findByUserUsername(String username);

    public boolean existsByUserUsernameAndTitle(String username, String title);
}
