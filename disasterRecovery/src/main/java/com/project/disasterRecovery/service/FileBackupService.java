package com.project.disasterRecovery.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.springframework.stereotype.Service;

@Service
public class FileBackupService {
	private static final String SOURCE_DIR = "sample-data";
	
	public String backupFiles(Long backupId) throws IOException{
		File sourceFolder = new File(SOURCE_DIR);
        if (!sourceFolder.exists() || !sourceFolder.isDirectory()) {
            throw new RuntimeException("Source folder not found");
        }
        
        String backupDirPath = "backup-system/file-backup/" + backupId;
        File backupDir = new File(backupDirPath);

        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }
        
        for (File file : sourceFolder.listFiles()) {
            Path sourcePath = file.toPath();
            Path targetPath = new File(backupDir, file.getName()).toPath();

            Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
       
        }
        return backupDirPath;
    }
}
