package com.project.disasterRecovery.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.disasterRecovery.entity.BackupMetadata;

public interface BackupRepository extends JpaRepository<BackupMetadata, Long>{

}
