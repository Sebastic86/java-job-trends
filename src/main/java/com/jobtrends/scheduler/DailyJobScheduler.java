package com.jobtrends.scheduler;

import com.jobtrends.service.JobFetchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DailyJobScheduler {

    private static final Logger log = LoggerFactory.getLogger(DailyJobScheduler.class);

    private final JobFetchService jobFetchService;

    public DailyJobScheduler(JobFetchService jobFetchService) {
        this.jobFetchService = jobFetchService;
    }

    @Scheduled(cron = "${job.scheduler.cron:0 0 8 * * *}")
    public void runDailyFetch() {
        log.info("Scheduled job fetch starting...");
        jobFetchService.fetchAll();
    }
}
