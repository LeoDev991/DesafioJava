package com.smartbudget.repository;

import com.smartbudget.entity.AudioHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AudioHistoryRepository extends JpaRepository<AudioHistoryEntity, UUID> {
}
