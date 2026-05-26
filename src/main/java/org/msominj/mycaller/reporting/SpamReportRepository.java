package org.msominj.mycaller.reporting;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpamReportRepository extends JpaRepository<SpamReportEntity, Long> {

    int countByPhoneNumber(String phoneNumber);

    @Query("""
            select count(distinct report.phoneNumber)
            from SpamReportEntity report
            """)
    long countDistinctPhoneNumbers();

    int countByPhoneNumberAndCategory(String phoneNumber, SpamCategory category);

    @Query("""
            select new org.msominj.mycaller.reporting.SpamReportSummary(report.phoneNumber, count(report))
            from SpamReportEntity report
            where report.category <> :category
            group by report.phoneNumber
            order by count(report) desc
            """)
    List<SpamReportSummary> findTopSpamNumbers(Pageable pageable, @Param("category") SpamCategory category);

    @Query("""
            select count(report)
            from SpamReportEntity report
            where report.phoneNumber = :phoneNumber and report.category <> :category
            """)
    int countByPhoneNumberAndCategoryNot(@Param("phoneNumber") String phoneNumber, @Param("category") SpamCategory category);
}
