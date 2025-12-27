package com.audio.transcribe;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/api/transcribe")
public class TranscriptionController {

    private final OpenAiAudioTranscriptionModel transcriptionModel;

    // ✅ Inject model, NOT apiKey
    public TranscriptionController(OpenAiAudioTranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    @PostMapping
    public ResponseEntity<String> transcribeAudio(
            @RequestParam("file") MultipartFile file) throws IOException {

        File tempFile = File.createTempFile("audio", ".wav");
        file.transferTo(tempFile);

        try {
            OpenAiAudioTranscriptionOptions options =
                    OpenAiAudioTranscriptionOptions.builder()
                            .responseFormat(OpenAiAudioApi.TranscriptResponseFormat.TEXT)
                            .language("en")
                            .temperature(0f)
                            .build();

            AudioTranscriptionPrompt prompt =
                    new AudioTranscriptionPrompt(
                            new FileSystemResource(tempFile),
                            options
                    );

            AudioTranscriptionResponse response =
                    transcriptionModel.call(prompt);

            return ResponseEntity.ok(response.getResult().getOutput());

        } finally {
            tempFile.delete();
        }
    }
}
