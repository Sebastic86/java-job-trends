package com.jobtrends.repository;

import com.jobtrends.model.JobCount;
import com.jobtrends.model.Keyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobCountRepository extends JpaRepository<JobCount, Long> {

    Optional<JobCount> findByKeywordAndSourceAndRecordedDate(Keyword keyword, String source, LocalDate recordedDate);

    @Query("SELECT jc FROM JobCount jc JOIN FETCH jc.keyword k " +
           "WHERE jc.recordedDate >= :since " +
           "ORDER BY k.name ASC, jc.recordedDate ASC")
    List<JobCount> findAllSince(@Param("since") LocalDate since);

    @Query("SELECT jc FROM JobCount jc JOIN FETCH jc.keyword k " +
           "WHERE jc.recordedDate = :date " +
           "ORDER BY k.name ASC")
    List<JobCount> findAllByRecordedDate(@Param("date") LocalDate date);
}
