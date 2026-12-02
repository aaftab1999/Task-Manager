package service;

import parser.HttpLlmClient;
import parser.LlmClient;

public class BreakdownStrategyFactory {
    private BreakdownStrategyFactory() {
    }

    public static BreakdownStrategy getStrategy() {
        String key = System.getenv("LLM_API_KEY");
        if (key == null || key.isBlank()) {
            return new RuleBasedBreakdownStrategy();
        }
        String provider = System.getenv("LLM_PROVIDER");
        String model = System.getenv("LLM_MODEL");
        LlmClient client = new HttpLlmClient(key, provider, model);
        return new LlmBreakdownStrategy(client);
    }
}
