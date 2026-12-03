package parser;

import exception.ServiceUnavailableException;

public class ParserFactory {
    private ParserFactory() {
    }

    /**
     * Returns LLM parser when a key is present; rule-based parser otherwise
     * (offline mode).
     */
    public static TaskParser getParser() {
        String key = System.getenv("LLM_API_KEY");
        if (key == null || key.isBlank()) {
            return new RuleBasedTaskParser();
        }
        String provider = System.getenv("LLM_PROVIDER");
        String model = System.getenv("LLM_MODEL");
        LlmClient client = new HttpLlmClient(key, provider, model);
        return new LlmTaskParser(client);
    }

    /**
     * Returns LLM parser only; throws 503 when no key is set. Used by
     * createTaskFromText.
     */
    public static TaskParser getLlmParser() {
        String key = System.getenv("LLM_API_KEY");
        if (key == null || key.isBlank()) {
            throw new ServiceUnavailableException("LLM_API_KEY is not set");
        }
        String provider = System.getenv("LLM_PROVIDER");
        String model = System.getenv("LLM_MODEL");
        LlmClient client = new HttpLlmClient(key, provider, model);
        return new LlmTaskParser(client);
    }

    public static TaskParser getParser(LlmClient client) {
        if (client != null) {
            return new LlmTaskParser(client);
        }
        return getParser();
    }
}