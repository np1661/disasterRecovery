package com.project.disasterRecovery.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.disasterRecovery.entity.RestoreLog;

public interface RestoreRepository extends JpaRepository<RestoreLog, Long>{

}
