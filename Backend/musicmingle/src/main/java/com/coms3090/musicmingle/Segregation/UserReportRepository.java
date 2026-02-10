// UserReportRepository.java
package com.coms3090.musicmingle.Segregation;

import com.coms3090.musicmingle.UserInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserReportRepository extends JpaRepository<UserReport, Long> {
    List<UserReport> findByStatus(UserReport.ReportStatus status);
    List<UserReport> findByReporter(UserInfo reporter);
    List<UserReport> findByReported(UserInfo reported);
    boolean existsByReporterAndReportedAndStatus(UserInfo reporter, UserInfo reported, UserReport.ReportStatus status);
}