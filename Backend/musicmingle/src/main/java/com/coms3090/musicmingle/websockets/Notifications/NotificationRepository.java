package com.coms3090.musicmingle.websockets.Notifications;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.ArrayList;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    public ArrayList<Notification> findByUsername(String username);
}
