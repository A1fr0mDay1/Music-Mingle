// UserBlock.java
package com.coms3090.musicmingle.Segregation;

import com.coms3090.musicmingle.UserInfo;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class UserBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "blocker_id")
    private UserInfo blocker;

    @ManyToOne
    @JoinColumn(name = "blocked_id")
    private UserInfo blocked;

    private LocalDateTime blockDate = LocalDateTime.now();

    // Constructors
    public UserBlock() {}

    public UserBlock(UserInfo blocker, UserInfo blocked) {
        this.blocker = blocker;
        this.blocked = blocked;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public UserInfo getBlocker() {
        return blocker;
    }

    public void setBlocker(UserInfo blocker) {
        this.blocker = blocker;
    }

    public UserInfo getBlocked() {
        return blocked;
    }

    public void setBlocked(UserInfo blocked) {
        this.blocked = blocked;
    }

    public LocalDateTime getBlockDate() {
        return blockDate;
    }
}