package com.smartbudget.repository;

import com.smartbudget.entity.AiInteractionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AiInteractionRepository extends JpaRepository<AiInteractionEntity, UUID> {
}
