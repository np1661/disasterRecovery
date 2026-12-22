package com.project.disasterRecovery.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.project.disasterRecovery.entity.BackupMetadata;
import com.project.disasterRecovery.repository.BackupRepository;
import com.project.disasterRecovery.util.ChecksumUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BackupService {
	
	private static final Logger log = LoggerFactory.getLogger(BackupService.class);
	
	private final BackupRepository backupRepository;
    private final DatabaseBackupService databaseBackupService;
    private final FileBackupService fileBackupService;
    
    public BackupMetadata startBackup() {
    	BackupMetadata metadata = new BackupMetadata();
        metadata.setType("FULL");
        metadata.setTimestamp(LocalDateTime.now());
        metadata.setStatus("IN_PROGRESS");
        
        metadata = backupRepository.save(metadata);
        
        int maxRetries = 3;
        int attempt = 0;
        
        while (attempt < maxRetries) {
        	try {
                attempt++;
                System.out.println("Backup attempt: " + attempt);
                String dbPath = databaseBackupService.backupDatabase(metadata.getId());
                String checksum = ChecksumUtil.generateChecksum(dbPath);
                metadata.setChecksum(checksum);
                String filePath = fileBackupService.backupFiles(metadata.getId());
                metadata.setLocation(dbPath + " | " + filePath);
                metadata.setStatus("SUCCESS");
                log.info("Backup successful for ID: {}", metadata.getId());
                break;
            }catch (Exception e) {
            	log.info("Backup attempt: {}", attempt);
                if (attempt == maxRetries) {
                    metadata.setStatus("FAILED");
                } else {
                	log.warn("Retrying backup...");
                }
            }
        }
        return backupRepository.save(metadata);
    }
    
    public BackupMetadata getStatus(Long id) {
        return backupRepository.findById(id).orElseThrow(() -> new RuntimeException("Backup not found"));
    }
}
