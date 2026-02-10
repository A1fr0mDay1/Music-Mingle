package com.coms3090.musicmingle.websockets.chat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByRecipientAndReadFalse(String username);

    // You might also want this method:
    @Modifying
    @Query("UPDATE Message m SET m.read = true WHERE m.recipient = :username AND m.read = false")
    void markAllAsReadForUser(@Param("username") String username);
}
