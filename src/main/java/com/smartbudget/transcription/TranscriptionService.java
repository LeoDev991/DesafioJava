package com.smartbudget.transcription;

import com.smartbudget.dto.AudioTranscriptionResponse;
import com.smartbudget.entity.AudioHistoryEntity;
import com.smartbudget.entity.AudioOperation;
import com.smartbudget.exception.BadRequestException;
import com.smartbudget.repository.AudioHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class TranscriptionService {

    private static final Set<String> SUPPORTED_TYPES = Set.of("audio/mpeg", "audio/mp3", "audio/wav", "audio/x-wav");

    private final TranscriptionModel transcriptionModel;
    private final AudioHistoryRepository audioHistoryRepository;

    @Transactional
    public AudioTranscriptionResponse transcribe(MultipartFile file) {
        validate(file);
        var response = transcriptionModel.call(new AudioTranscriptionPrompt(file.getResource()));
        String transcript = response.getResult().getOutput();
        var history = audioHistoryRepository.save(AudioHistoryEntity.builder()
                .originalFileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .transcript(transcript)
                .operation(AudioOperation.TRANSCRIPTION)
                .build());
        return new AudioTranscriptionResponse(history.getId(), transcript);
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Arquivo de audio e obrigatorio");
        }
        if (!SUPPORTED_TYPES.contains(file.getContentType())) {
            throw new BadRequestException("Formato de audio nao suportado. Envie mp3 ou wav");
        }
    }
}
