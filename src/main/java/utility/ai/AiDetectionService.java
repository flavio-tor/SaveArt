package utility.ai;

import bean.AiCheckRequestBean;
import bean.AiCheckResponseBean;

//contratto verso "AI or Not": il controller conosce solo questa interfaccia, non chi la realizza
public interface AiDetectionService {

    AiCheckResponseBean check(AiCheckRequestBean request);
}