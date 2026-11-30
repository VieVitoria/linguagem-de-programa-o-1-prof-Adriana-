package dio.budgeting.infrastructure.ai;

import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/** Orquestra o fluxo: áudio -> texto -> IA (com tools) -> texto -> áudio. */
@Service
public class VoiceAssistantService {

    private final TranscriptionModel transcriptionModel;
    private final ChatClient chatClient;
    private final TextToSpeechModel textToSpeechModel;

    public VoiceAssistantService(TranscriptionModel transcriptionModel,
                                 ChatClient chatClient,
                                 TextToSpeechModel textToSpeechModel) {
        this.transcriptionModel = transcriptionModel;
        this.chatClient = chatClient;
        this.textToSpeechModel = textToSpeechModel;
    }

    /** Fluxo completo: devolve o MP3 da resposta. */
    public byte[] handleVoice(Resource audio) {
        String command = transcriptionModel.transcribe(audio);
        String answer = handleText(command);
        return textToSpeechModel.call(answer);
    }

    /** Só texto -> texto. Útil para testar a IA e as tools sem enviar áudio. */
    public String handleText(String message) {
        return chatClient.prompt().user(message).call().content();
    }
}
