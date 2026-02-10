// ModerationController.java
package com.coms3090.musicmingle.Segregation;

import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.UserInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/moderation")
public class ModerationController {

    @Autowired
    private UserInfoRepository userInfoRepository;

    @Autowired
    private UserReportRepository userReportRepository;

    @Autowired
    private UserBlockRepository userBlockRepository;

    // Report a user
    @Operation(summary = "Report a user", description = "Creates a report against a user for review by moderators or admins.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report submitted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping("/report")
    public ResponseEntity<Map<String, Object>> reportUser(@RequestBody ReportRequestDTO reportRequest) {
        Map<String, Object> response = new HashMap<>();

        String reporterUsername = reportRequest.getReporterUsername();
        String reportedUsername = reportRequest.getReportedUsername();
        String reason = reportRequest.getReason();

        // Check if users exist
        if (!userInfoRepository.existsByUsername(reporterUsername) ||
                !userInfoRepository.existsByUsername(reportedUsername)) {
            response.put("status", "error");
            response.put("message", "One or both users not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Check if users are the same
        if (reporterUsername.equals(reportedUsername)) {
            response.put("status", "error");
            response.put("message", "Cannot report yourself");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        UserInfo reporter = userInfoRepository.findByUsername(reporterUsername);
        UserInfo reported = userInfoRepository.findByUsername(reportedUsername);

        // Check if there's already a pending report
        if (userReportRepository.existsByReporterAndReportedAndStatus(
                reporter, reported, UserReport.ReportStatus.PENDING)) {
            response.put("status", "error");
            response.put("message", "A pending report already exists for this user");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Create and save the report
        UserReport report = new UserReport(reporter, reported, reason);
        userReportRepository.save(report);

        response.put("status", "success");
        response.put("message", "Report submitted successfully");
        response.put("reportId", report.getId());
        return ResponseEntity.ok(response);
    }

    // Block a user
    @Operation(summary = "Block a user", description = "Allows a user to block another user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User blocked successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping("/block")
    @Transactional
    public ResponseEntity<Map<String, Object>> blockUser(@RequestBody BlockRequestDTO blockRequest) {
        Map<String, Object> response = new HashMap<>();

        String blockerUsername = blockRequest.getBlockerUsername();
        String blockedUsername = blockRequest.getBlockedUsername();

        // Check if users exist
        if (!userInfoRepository.existsByUsername(blockerUsername) ||
                !userInfoRepository.existsByUsername(blockedUsername)) {
            response.put("status", "error");
            response.put("message", "One or both users not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Check if users are the same
        if (blockerUsername.equals(blockedUsername)) {
            response.put("status", "error");
            response.put("message", "Cannot block yourself");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        UserInfo blocker = userInfoRepository.findByUsername(blockerUsername);
        UserInfo blocked = userInfoRepository.findByUsername(blockedUsername);

        // Check if already blocked
        if (userBlockRepository.existsByBlockerAndBlocked(blocker, blocked)) {
            response.put("status", "error");
            response.put("message", "User is already blocked");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Create block
        UserBlock block = new UserBlock(blocker, blocked);
        userBlockRepository.save(block);

        // If users are following each other, remove the follows
        if (blocker.isFollowing(blocked)) {
            blocker.getFollowing().remove(blocked);
            blocked.getFollowers().remove(blocker);
            userInfoRepository.save(blocker);
            userInfoRepository.save(blocked);
        }

        response.put("status", "success");
        response.put("message", "User blocked successfully");
        response.put("blockId", block.getId());
        return ResponseEntity.ok(response);
    }

    // Unblock a user
    @Operation(summary = "Unblock a user", description = "Allows a user to unblock a previously blocked user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User unblocked successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "404", description = "User or block not found")
    })
    @DeleteMapping("/block")
    @Transactional
    public ResponseEntity<Map<String, Object>> unblockUser(@RequestBody BlockRequestDTO unblockRequest) {
        Map<String, Object> response = new HashMap<>();

        String blockerUsername = unblockRequest.getBlockerUsername();
        String blockedUsername = unblockRequest.getBlockedUsername();

        // Check if users exist
        if (!userInfoRepository.existsByUsername(blockerUsername) ||
                !userInfoRepository.existsByUsername(blockedUsername)) {
            response.put("status", "error");
            response.put("message", "One or both users not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        UserInfo blocker = userInfoRepository.findByUsername(blockerUsername);
        UserInfo blocked = userInfoRepository.findByUsername(blockedUsername);

        // Check if block exists
        if (!userBlockRepository.existsByBlockerAndBlocked(blocker, blocked)) {
            response.put("status", "error");
            response.put("message", "Block not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Remove block
        userBlockRepository.deleteByBlockerAndBlocked(blocker, blocked);

        response.put("status", "success");
        response.put("message", "User unblocked successfully");
        return ResponseEntity.ok(response);
    }

    // Get pending reports (for moderators/admins)
    @Operation(summary = "Get pending reports", description = "Returns a list of all pending reports. Requires moderator or admin privileges.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reports retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Insufficient privileges")
    })
    @PostMapping("/reports/pending")
    public ResponseEntity<Map<String, Object>> getPendingReports(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        String modUsername = request.get("modUsername");

        // Check if user exists and has moderator privileges
        if (!userInfoRepository.existsByUsername(modUsername)) {
            response.put("status", "error");
            response.put("message", "User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        UserInfo mod = userInfoRepository.findByUsername(modUsername);
        if (!mod.hasModeratorPrivileges()) {
            response.put("status", "error");
            response.put("message", "Insufficient privileges");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        // Get all pending reports
        List<UserReport> pendingReports = userReportRepository.findByStatus(UserReport.ReportStatus.PENDING);

        response.put("status", "success");
        response.put("reports", pendingReports);
        return ResponseEntity.ok(response);
    }

    // Resolve a report (for moderators/admins)
    @Operation(summary = "Resolve a report", description = "Allows a moderator or admin to approve or dismiss a report.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report resolved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "403", description = "Insufficient privileges"),
            @ApiResponse(responseCode = "404", description = "Report not found")
    })
    @PutMapping("/reports/{reportId}/resolve")
    public ResponseEntity<Map<String, Object>> resolveReport(
            @PathVariable Long reportId,
            @RequestBody ResolveReportDTO resolveRequest) {

        Map<String, Object> response = new HashMap<>();

        String modUsername = resolveRequest.getModUsername();
        UserReport.ReportStatus resolution = resolveRequest.getResolution();
        String notes = resolveRequest.getNotes();

        // Check if user exists and has moderator privileges
        if (!userInfoRepository.existsByUsername(modUsername)) {
            response.put("status", "error");
            response.put("message", "User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        UserInfo mod = userInfoRepository.findByUsername(modUsername);
        if (!mod.hasModeratorPrivileges()) {
            response.put("status", "error");
            response.put("message", "Insufficient privileges");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        // Check if report exists
        if (!userReportRepository.existsById(reportId)) {
            response.put("status", "error");
            response.put("message", "Report not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Get report
        UserReport report = userReportRepository.findById(reportId).get();

        // Check if report is already resolved
        if (report.getStatus() != UserReport.ReportStatus.PENDING) {
            response.put("status", "error");
            response.put("message", "Report already resolved");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Validate resolution status
        if (resolution != UserReport.ReportStatus.APPROVED && resolution != UserReport.ReportStatus.DISMISSED) {
            response.put("status", "error");
            response.put("message", "Invalid resolution status");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Update report
        report.setStatus(resolution);
        report.setResolvedBy(mod);
        report.setResolutionDate(LocalDateTime.now());
        report.setResolutionNotes(notes);
        userReportRepository.save(report);

        // If report is approved, automatically block the reported user for the reporter
        if (resolution == UserReport.ReportStatus.APPROVED) {
            // Check if they're already blocked
            if (!userBlockRepository.existsByBlockerAndBlocked(report.getReporter(), report.getReported())) {
                UserBlock block = new UserBlock(report.getReporter(), report.getReported());
                userBlockRepository.save(block);

                // If users are following each other, remove the follows
                if (report.getReporter().isFollowing(report.getReported())) {
                    report.getReporter().getFollowing().remove(report.getReported());
                    report.getReported().getFollowers().remove(report.getReporter());
                    userInfoRepository.save(report.getReporter());
                    userInfoRepository.save(report.getReported());
                }
            }
        }

        response.put("status", "success");
        response.put("message", "Report resolved successfully");
        return ResponseEntity.ok(response);
    }

    // Get blocked users
    @Operation(summary = "Get blocked users", description = "Returns a list of users blocked by the specified user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Blocked users retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping("/blocks")
    public ResponseEntity<Map<String, Object>> getBlockedUsers(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        String username = request.get("username");

        // Check if user exists
        if (!userInfoRepository.existsByUsername(username)) {
            response.put("status", "error");
            response.put("message", "User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        UserInfo user = userInfoRepository.findByUsername(username);

        // Get blocked users
        List<UserBlock> blocks = userBlockRepository.findByBlocker(user);

        response.put("status", "success");
        response.put("blocks", blocks);
        return ResponseEntity.ok(response);
    }

    // Check if a user is blocked
    @Operation(summary = "Check if a user is blocked", description = "Checks if a user has blocked another user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Check completed successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping("/isBlocked")
    public ResponseEntity<Map<String, Object>> isUserBlocked(@RequestBody BlockRequestDTO checkRequest) {
        Map<String, Object> response = new HashMap<>();

        String blockerUsername = checkRequest.getBlockerUsername();
        String blockedUsername = checkRequest.getBlockedUsername();

        // Check if users exist
        if (!userInfoRepository.existsByUsername(blockerUsername) ||
                !userInfoRepository.existsByUsername(blockedUsername)) {
            response.put("status", "error");
            response.put("message", "One or both users not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        UserInfo blocker = userInfoRepository.findByUsername(blockerUsername);
        UserInfo blocked = userInfoRepository.findByUsername(blockedUsername);

        boolean isBlocked = userBlockRepository.existsByBlockerAndBlocked(blocker, blocked);

        response.put("status", "success");
        response.put("blocked", isBlocked);
        return ResponseEntity.ok(response);
    }

    // Update user role (admin only)
    @Operation(summary = "Update user role", description = "Changes a user's role. Requires admin privileges.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role updated successfully"),
            @ApiResponse(responseCode = "403", description = "Insufficient privileges"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/users/{username}/role")
    public ResponseEntity<Map<String, Object>> updateUserRole(
            @PathVariable String username,
            @RequestBody UpdateRoleDTO updateRequest) {

        Map<String, Object> response = new HashMap<>();

        String adminUsername = updateRequest.getAdminUsername();
        UserInfo.UserRole newRole = updateRequest.getNewRole();

        // Check if users exist
        if (!userInfoRepository.existsByUsername(username) ||
                !userInfoRepository.existsByUsername(adminUsername)) {
            response.put("status", "error");
            response.put("message", "One or both users not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        UserInfo admin = userInfoRepository.findByUsername(adminUsername);
        if (!admin.hasAdminPrivileges()) {
            response.put("status", "error");
            response.put("message", "Insufficient privileges");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        UserInfo user = userInfoRepository.findByUsername(username);

        // Update role
        user.setRole(newRole);
        userInfoRepository.save(user);

        response.put("status", "success");
        response.put("message", "User role updated successfully");
        return ResponseEntity.ok(response);
    }
}