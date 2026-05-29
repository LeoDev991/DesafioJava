package com.smartbudget.controller;

import com.smartbudget.ai.AssistantService;
import com.smartbudget.dto.AssistantChatRequest;
import com.smartbudget.dto.AssistantChatResponse;
import com.smartbudget.dto.AudioTranscriptionResponse;
import com.smartbudget.dto.FinancialInsightResponse;
import com.smartbudget.dto.ParseTransactionRequest;
import com.smartbudget.dto.ParsedTransaction;
import com.smartbudget.dto.SpeechRequest;
import com.smartbudget.dto.SpeechResponse;
import com.smartbudget.transcription.TranscriptionService;
import com.smartbudget.voice.SpeechSynthesisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.YearMonth;
import java.util.UUID;

@RestController
@RequestMapping("/assistant")
@RequiredArgsConstructor
public class AssistantController {

    private final AssistantService assistantService;
    private final TranscriptionService transcriptionService;
    private final SpeechSynthesisService speechSynthesisService;

    @PostMapping("/chat")
    public ResponseEntity<AssistantChatResponse> chat(@Valid @RequestBody AssistantChatRequest request) {
        return ResponseEntity.ok(assistantService.chat(request));
    }

    @PostMapping("/parse-transaction")
    public ResponseEntity<ParsedTransaction> parseTransaction(@Valid @RequestBody ParseTransactionRequest request) {
        return ResponseEntity.ok(assistantService.parse(request));
    }

    @GetMapping("/insights")
    public ResponseEntity<FinancialInsightResponse> insights(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return ResponseEntity.ok(assistantService.insights(month));
    }

    @PostMapping(value = "/audio/transcribe", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AudioTranscriptionResponse> transcribe(@RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(transcriptionService.transcribe(file));
    }

    @PostMapping("/audio/speech")
    public ResponseEntity<SpeechResponse> speech(@Valid @RequestBody SpeechRequest request) {
        return ResponseEntity.ok(speechSynthesisService.synthesize(request));
    }

    @GetMapping("/audio/speech/{id}/download")
    public ResponseEntity<Resource> downloadSpeech(@PathVariable UUID id) {
        Resource resource = speechSynthesisService.download(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
