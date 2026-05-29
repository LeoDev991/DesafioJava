package com.smartbudget.voice;

import com.smartbudget.dto.SpeechRequest;
import com.smartbudget.dto.SpeechResponse;
import com.smartbudget.entity.AudioHistoryEntity;
import com.smartbudget.entity.AudioOperation;
import com.smartbudget.exception.ResourceNotFoundException;
import com.smartbudget.repository.AudioHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SpeechSynthesisService {

    private final TextToSpeechModel textToSpeechModel;
    private final AudioHistoryRepository audioHistoryRepository;

    @Transactional
    public SpeechResponse synthesize(SpeechRequest request) {
        var speech = textToSpeechModel.call(new TextToSpeechPrompt(request.text()));
        byte[] audio = speech.getResult().getOutput();

        try {
            Path file = Files.createTempFile("smart-budget-speech-", ".mp3");
            Files.write(file, audio);
            var history = audioHistoryRepository.save(AudioHistoryEntity.builder()
                    .originalFileName(file.getFileName().toString())
                    .contentType("audio/mpeg")
                    .generatedAudioPath(file.toAbsolutePath().toString())
                    .operation(AudioOperation.SPEECH)
                    .build());
            return new SpeechResponse(history.getId(), "audio/mpeg", "/assistant/audio/speech/" + history.getId() + "/download");
        } catch (IOException ex) {
            throw new IllegalStateException("Nao foi possivel gerar o arquivo de audio", ex);
        }
    }

    @Transactional(readOnly = true)
    public Resource download(UUID id) {
        var history = audioHistoryRepository.findById(id)
                .filter(item -> item.getOperation() == AudioOperation.SPEECH)
                .orElseThrow(() -> new ResourceNotFoundException("Audio sintetizado nao encontrado"));
        return new FileSystemResource(history.getGeneratedAudioPath());
    }
}
