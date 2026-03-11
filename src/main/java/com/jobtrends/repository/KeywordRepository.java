package com.jobtrends.repository;

import com.jobtrends.model.Keyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KeywordRepository extends JpaRepository<Keyword, Long> {

    List<Keyword> findAllByOrderByNameAsc();

    List<Keyword> findByActiveTrueOrderByNameAsc();

    Optional<Keyword> findByNameIgnoreCase(String name);
}
