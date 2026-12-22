package com.project.disasterRecovery.service;

import java.io.File;
import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.project.disasterRecovery.util.CompressionUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class DatabaseBackupService {
	
	private static final Logger log = LoggerFactory.getLogger(DatabaseBackupService.class);
	
	@Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${spring.datasource.url}")
    private String dbUrl;
    
    
	public String backupDatabase(Long backupId) throws IOException, InterruptedException {
		String dbName = dbUrl.substring(dbUrl.lastIndexOf("/") + 1);
		
		String backupDir = "backup-system/db-backups";
        File dir = new File(backupDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        String filePath = backupDir + "/db-backup-" + backupId + ".sql";
        
        ProcessBuilder processBuilder = new ProcessBuilder("C:\\Program Files\\mysql-8.0.31-winx64\\bin\\mysqldump.exe",
        		"-u" + username,
        		"-p" + password,
        		dbName,
        		"--ignore-table=" + dbName + ".backup_metadata",
        	    "--ignore-table=" + dbName + ".restore_log",
        		"-r",
        		filePath);
        Process process = processBuilder.start();
   
        int processComplete = process.waitFor();
        
        if (processComplete == 0) {
        	try {
                String zipPath = CompressionUtil.zipFile(filePath);
                CompressionUtil.encryptFile(zipPath);
            } catch (Exception e) {
            	log.error("Compression/Encryption failed: {}", e.getMessage());
            }
        	return filePath;
        }else {
            String error = new String(process.getErrorStream().readAllBytes());
            throw new RuntimeException("Database backup failed: " + error);
        }
    }	
}
