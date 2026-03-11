package com.jobtrends.service;

import com.jobtrends.model.JobCount;
import com.jobtrends.repository.JobCountRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class TrendService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    private final JobCountRepository jobCountRepository;

    public TrendService(JobCountRepository jobCountRepository) {
        this.jobCountRepository = jobCountRepository;
    }

    /**
     * Returns chart-ready data for the past {@code days} days.
     *
     * @return map of keyword name → list of [dateString, count] pairs, sorted by date
     */
    public Map<String, List<long[]>> getChartData(int days) {
        LocalDate since = LocalDate.now().minusDays(days);
        List<JobCount> counts = jobCountRepository.findAllSince(since);

        // Group by keyword, aggregate counts per date (sum across sources)
        Map<String, Map<String, Long>> byKeywordThenDate = new LinkedHashMap<>();
        for (JobCount jc : counts) {
            String keyword = jc.getKeyword().getName();
            String date = jc.getRecordedDate().format(DATE_FMT);
            byKeywordThenDate
                .computeIfAbsent(keyword, k -> new TreeMap<>())
                .merge(date, (long) jc.getCount(), Long::sum);
        }

        // Convert to list of [epochDay, count] for Chart.js
        Map<String, List<long[]>> result = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, Long>> entry : byKeywordThenDate.entrySet()) {
            List<long[]> points = new ArrayList<>();
            for (Map.Entry<String, Long> point : entry.getValue().entrySet()) {
                long epochDay = LocalDate.parse(point.getKey(), DATE_FMT).toEpochDay();
                points.add(new long[]{epochDay, point.getValue()});
            }
            result.put(entry.getKey(), points);
        }
        return result;
    }

    /**
     * Returns the latest recorded count per keyword (across all sources combined).
     * Map of keyword name → latest count (or null if no data).
     */
    public Map<String, Integer> getLatestCounts() {
        List<JobCount> today = jobCountRepository.findAllByRecordedDate(LocalDate.now());
        if (today.isEmpty()) {
            today = jobCountRepository.findAllByRecordedDate(LocalDate.now().minusDays(1));
        }

        Map<String, Integer> result = new LinkedHashMap<>();
        for (JobCount jc : today) {
            result.merge(jc.getKeyword().getName(), jc.getCount(), Integer::sum);
        }
        return result;
    }
}
