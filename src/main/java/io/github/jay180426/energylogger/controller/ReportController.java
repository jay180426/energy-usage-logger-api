package io.github.jay180426.energylogger.controller;

import io.github.jay180426.energylogger.dto.DailyReportResponse;
import io.github.jay180426.energylogger.dto.TopReportResponse;
import io.github.jay180426.energylogger.service.ReportService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/daily")
    public DailyReportResponse daily(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reportService.daily(date);
    }

    @GetMapping("/top")
    public TopReportResponse top(@RequestParam(defaultValue = "7") int days) {
        return reportService.top(days);
    }
}
