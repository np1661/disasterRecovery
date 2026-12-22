package com.project.disasterRecovery.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.project.disasterRecovery.service.BackupService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BackupScheduler {
	private final BackupService backupService;

    @Scheduled(cron = "0 0 * * * ?")
    public void runBackup() {
        System.out.println("Scheduled backup started...");
        backupService.startBackup();
    }
}
