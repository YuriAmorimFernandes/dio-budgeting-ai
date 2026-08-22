package dio.budgeting;

import dio.budgeting.application.ListTransactionsByCategoryUseCase;
import dio.budgeting.application.PersistTransactionUseCase;
import dio.budgeting.infrastructure.ElevenLabsService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/gemini")
public class GeminiTransactionController {

    private final ChatClient chatClient;
    private final ElevenLabsService elevenLabsService;

    public GeminiTransactionController(ChatClient.Builder builder,
                                       PersistTransactionUseCase persistTransactionUseCase,
                                       ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase,
                                       ElevenLabsService elevenLabsService) {
        this.elevenLabsService = elevenLabsService;
        this.chatClient = builder
                .defaultTools(persistTransactionUseCase, listTransactionsByCategoryUseCase)
                .defaultSystem("Você é um assistente financeiro inteligente. Ouça o áudio do usuário e decida qual ferramenta usar. " +
                        "Se o usuário relatar um gasto novo, use a ferramenta 'persist-transaction' (lembre-se que o valor deve ser enviado em centavos, ex: 50 reais = 5000). " +
                        "Se o usuário perguntar quanto gastou ou quiser ver gastos passados, use a ferramenta 'list-transactions-by-category' passando a categoria correta em inglês. " +
                        "Seja direto e objetivo na resposta de texto.")
                .build();
    }

    @PostMapping(value = "/transact", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mpeg")
    public ResponseEntity<byte[]> processAudioTransaction(@RequestParam("file") MultipartFile file) {

        // 1. O Gemini ouve e toma as ações no banco
        String textResponse = chatClient.prompt()
                .user(userSpec -> userSpec
                        .text("Por favor, ouça este áudio e execute a ação financeira apropriada.")
                        .media(MimeTypeUtils.parseMimeType(file.getContentType()), file.getResource())
                )
                .call()
                .content();

        // 2. O ElevenLabs sintetiza a resposta em áudio de voz
        byte[] audioResponse = elevenLabsService.textToSpeech(textResponse);

        // 3. Retornamos o arquivo de áudio diretamente para tocar no Postman
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"response.mp3\"")
                .contentType(MediaType.valueOf("audio/mpeg"))
                .body(audioResponse);
    }
}