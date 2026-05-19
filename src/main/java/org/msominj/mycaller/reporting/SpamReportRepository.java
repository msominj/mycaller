package org.msominj.mycaller.reporting;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SpamReportRepository extends JpaRepository<SpamReportEntity, Long> {

    int countByPhoneNumber(String phoneNumber);

    @Query("""
            select new org.msominj.mycaller.reporting.SpamReportSummary(report.phoneNumber, count(report))
            from SpamReportEntity report
            group by report.phoneNumber
            order by count(report) desc
            """)
    List<SpamReportSummary> findTopReportedNumbers(Pageable pageable);
}
