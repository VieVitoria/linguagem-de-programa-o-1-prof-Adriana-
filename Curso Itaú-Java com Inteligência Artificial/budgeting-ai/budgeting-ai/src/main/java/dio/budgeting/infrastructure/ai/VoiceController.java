package dio.budgeting.infrastructure.ai;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/ai")
class VoiceController {

    private final VoiceAssistantService assistant;

    VoiceController(VoiceAssistantService assistant) {
        this.assistant = assistant;
    }

    public record TextRequest(String message) {
    }

    /** Recebe um arquivo de áudio e devolve a resposta falada (MP3). */
    @PostMapping(value = "/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mpeg")
    ResponseEntity<byte[]> voice(@RequestParam("audio") MultipartFile audio) {
        byte[] mp3 = assistant.handleVoice(audio.getResource());
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("audio/mpeg")).body(mp3);
    }

    /** Versão em texto, para testar sem áudio. */
    @PostMapping("/text")
    Map<String, String> text(@RequestBody TextRequest request) {
        return Map.of("answer", assistant.handleText(request.message()));
    }
}
