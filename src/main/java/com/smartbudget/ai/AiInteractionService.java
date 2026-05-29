package com.smartbudget.ai;

import com.smartbudget.entity.AiInteractionEntity;
import com.smartbudget.entity.AiInteractionKind;
import com.smartbudget.repository.AiInteractionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiInteractionService {

    private final AiInteractionRepository repository;

    @Transactional
    public void record(String conversationId,
                       AiInteractionKind kind,
                       String input,
                       String output,
                       Map<String, Object> metadata) {
        repository.save(AiInteractionEntity.builder()
                .conversationId(conversationId)
                .kind(kind)
                .userInput(input)
                .assistantOutput(output)
                .metadata(metadata)
                .build());
    }
}
