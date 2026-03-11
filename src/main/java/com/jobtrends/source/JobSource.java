package com.jobtrends.source;

/**
 * Abstraction for job listing data sources.
 * Implement this interface to add support for a new job board or API.
 */
public interface JobSource {

    /** Unique identifier for this source (stored in DB). */
    String getName();

    /**
     * Fetch the total number of job postings matching the given keyword.
     * @return total count, or -1 if the fetch failed
     */
    int fetchCount(String keyword);

    /** Whether this source is configured and ready to use. */
    boolean isEnabled();
}
