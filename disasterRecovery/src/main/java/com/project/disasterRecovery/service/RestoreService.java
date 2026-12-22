package com.project.disasterRecovery.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.project.disasterRecovery.entity.BackupMetadata;
import com.project.disasterRecovery.entity.RestoreLog;
import com.project.disasterRecovery.repository.BackupRepository;
import com.project.disasterRecovery.repository.RestoreRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RestoreService {
	
	private final BackupRepository backupRepository;
    private final RestoreRepository restoreRepository;
    
    @Transactional
    public RestoreLog restoreBackup(Long backupId) {
    	BackupMetadata backup = backupRepository.findById(backupId).orElseThrow(() -> new RuntimeException("Backup not found"));
    	
    	if (backup.getLocation() == null) {
            throw new RuntimeException("Backup location is null. Cannot restore.");
        }
    	
        if (!"SUCCESS".equals(backup.getStatus())) {
            throw new RuntimeException("Only SUCCESS backups can be restored.");
        }
    	
    	 RestoreLog log = new RestoreLog();
         log.setBackupId(backupId);
         log.setStatus("IN_PROGRESS");
         log.setTime(LocalDateTime.now());
         
         log = restoreRepository.saveAndFlush(log);
         
         try {
             restoreDatabase(backup);
             restoreFiles(backup);
             log.setStatus("SUCCESS");
         } catch (Exception e) {
             e.printStackTrace();
             log.setStatus("FAILED");
             log.setMessage(e.getMessage());
         }
         return restoreRepository.save(log);
    }
    
    private void restoreDatabase(BackupMetadata backup) throws IOException, InterruptedException {
        String location = backup.getLocation().split("\\|")[0].trim();

        ProcessBuilder processBuilder = new ProcessBuilder(
            "C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysql.exe",
            "-u" + "root",
            "-p" + "root",
            "backup_system"
        );

        processBuilder.redirectInput(new File(location));
        Process process = processBuilder.start();
        int result = process.waitFor();
        if (result != 0) {
            throw new RuntimeException("DB restore failed");
        }
    }
    
    private void restoreFiles(BackupMetadata backup) throws IOException {
        String filePath = backup.getLocation().split("\\|")[1].trim();
        File backupDir = new File(filePath);
        File targetDir = new File("restored-files/" + backup.getId());

        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }
        for (File file : backupDir.listFiles()) {
            Files.copy(
                file.toPath(),
                new File(targetDir, file.getName()).toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
        }
    }
    
    public RestoreLog getRestoreStatus(Long id) {
        return restoreRepository.findById(id).orElseThrow(() -> new RuntimeException("Restore log not found"));
    }
}
