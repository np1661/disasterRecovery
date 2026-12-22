package com.project.disasterRecovery.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.disasterRecovery.entity.BackupMetadata;
import com.project.disasterRecovery.entity.RestoreLog;
import com.project.disasterRecovery.service.BackupService;
import com.project.disasterRecovery.service.RestoreService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/backup")
@RequiredArgsConstructor
public class BackupController {
	private final BackupService backupService;
	private final RestoreService restoreService;

    @PostMapping("/start")
    public BackupMetadata startBackup() {
        return backupService.startBackup();
    }

    @GetMapping("/status/{id}")
    public BackupMetadata getStatus(@PathVariable Long id) {
        return backupService.getStatus(id);
    }
    
    @PostMapping("/restore/{backupId}")
    public RestoreLog restore(@PathVariable Long backupId) {
        return restoreService.restoreBackup(backupId);
    }
    
    @GetMapping("/restore/status/{id}")
    public RestoreLog getRestoreStatus(@PathVariable Long id) {
        return restoreService.getRestoreStatus(id);
    }
}
