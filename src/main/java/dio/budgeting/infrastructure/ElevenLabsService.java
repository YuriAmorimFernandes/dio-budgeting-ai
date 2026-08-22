package dio.budgeting.infrastructure;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class ElevenLabsService {

    private final RestClient restClient;

    @Value("${elevenlabs.api-key}")
    private String apiKey;

    // ID de voz padrão e de altíssima qualidade (Roger / Multilingual)
    private static final String VOICE_ID = "CwhRBWXzGAHq8TQ4Fs17";

    public ElevenLabsService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.elevenlabs.io/v1")
                .build();
    }

    public byte[] textToSpeech(String text) {
        var requestBody = Map.of(
                "text", text,
                "model_id", "eleven_multilingual_v2"
        );

        return restClient.post()
                .uri("/text-to-speech/{voiceId}", VOICE_ID)
                .header("xi-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(byte[].class);
    }
}
