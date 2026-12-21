package utility.ai;

import bean.AiCheckRequestBean;
import bean.AiCheckResponseBean;

//realizzazione finta: l'API vera non viene usata.
public class DummyAiDetectionService implements AiDetectionService {

    private static final String AI_MARKER = "ai_generated"; //un file con questo testo nel nome risulta "generato da AI"

    @Override
    public AiCheckResponseBean check(AiCheckRequestBean request) {
        boolean ai = request.filePath().toLowerCase().contains(AI_MARKER);
        return new AiCheckResponseBean(ai, ai ? 0.95 : 0.05);
    }
}