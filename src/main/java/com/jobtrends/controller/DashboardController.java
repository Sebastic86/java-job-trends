package com.jobtrends.controller;

import com.jobtrends.service.JobFetchService;
import com.jobtrends.service.TrendService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final TrendService trendService;
    private final JobFetchService jobFetchService;

    public DashboardController(TrendService trendService, JobFetchService jobFetchService) {
        this.trendService = trendService;
        this.jobFetchService = jobFetchService;
    }

    @GetMapping("/")
    public String dashboard(@RequestParam(defaultValue = "90") int days, Model model) {
        Map<String, List<long[]>> chartData = trendService.getChartData(days);
        Map<String, Integer> latestCounts = trendService.getLatestCounts();

        model.addAttribute("chartData", chartData);
        model.addAttribute("latestCounts", latestCounts);
        model.addAttribute("days", days);
        model.addAttribute("hasData", !chartData.isEmpty());

        return "dashboard";
    }

    @PostMapping("/fetch")
    public String triggerFetch(RedirectAttributes redirectAttributes) {
        jobFetchService.fetchAll();
        redirectAttributes.addFlashAttribute("message", "Job counts fetched successfully.");
        return "redirect:/";
    }
}
