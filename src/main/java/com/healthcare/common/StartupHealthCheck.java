package com.healthcare.common;

import com.healthcare.report.ReportStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupHealthCheck implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupHealthCheck.class);

    private final ReportStorageService reportStorageService;

    public StartupHealthCheck(ReportStorageService reportStorageService) {
        this.reportStorageService = reportStorageService;
    }

    @Override
    public void run(ApplicationArguments args) {
        reportStorageService.validateStorageConfiguration();
        log.info("Startup checks completed successfully");
    }
}
