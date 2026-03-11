package com.jobtrends.service;

import com.jobtrends.model.JobCount;
import com.jobtrends.model.Keyword;
import com.jobtrends.repository.JobCountRepository;
import com.jobtrends.repository.KeywordRepository;
import com.jobtrends.source.JobSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class JobFetchService {

    private static final Logger log = LoggerFactory.getLogger(JobFetchService.class);

    private final KeywordRepository keywordRepository;
    private final JobCountRepository jobCountRepository;
    private final List<JobSource> jobSources;

    public JobFetchService(KeywordRepository keywordRepository,
                           JobCountRepository jobCountRepository,
                           List<JobSource> jobSources) {
        this.keywordRepository = keywordRepository;
        this.jobCountRepository = jobCountRepository;
        this.jobSources = jobSources;
    }

    /**
     * Fetches job counts for all active keywords from all enabled sources.
     * Skips entries already recorded today (idempotent).
     */
    public void fetchAll() {
        List<Keyword> keywords = keywordRepository.findByActiveTrueOrderByNameAsc();
        List<JobSource> enabledSources = jobSources.stream().filter(JobSource::isEnabled).toList();

        if (enabledSources.isEmpty()) {
            log.warn("No enabled job sources found — skipping fetch.");
            return;
        }

        LocalDate today = LocalDate.now();
        int saved = 0;

        for (Keyword keyword : keywords) {
            for (JobSource source : enabledSources) {
                // Skip if already recorded today
                if (jobCountRepository.findByKeywordAndSourceAndRecordedDate(keyword, source.getName(), today).isPresent()) {
                    log.debug("Already have count for '{}' / {} on {}, skipping.", keyword.getName(), source.getName(), today);
                    continue;
                }

                int count = source.fetchCount(keyword.getName());
                if (count < 0) {
                    log.warn("Source '{}' returned error for keyword '{}', skipping.", source.getName(), keyword.getName());
                    continue;
                }

                jobCountRepository.save(new JobCount(keyword, source.getName(), count, today));
                log.info("Saved count {} for keyword '{}' from source '{}'.", count, keyword.getName(), source.getName());
                saved++;
            }
        }

        log.info("Fetch complete. {} new records saved.", saved);
    }
}
