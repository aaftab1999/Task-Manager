package parser;

import exception.ServiceUnavailableException;

public class ParserFactory {
    private ParserFactory() {
    }

    public static TaskParser getParser() {
        String key = System.getenv("LLM_API_KEY");
        if (key == null || key.isBlank()) {
            throw new ServiceUnavailableException("LLM_API_KEY is not set");
        }
        String provider = System.getenv("LLM_PROVIDER");
        String model = System.getenv("LLM_MODEL");
        LlmClient client = new HttpLlmClient(key, provider, model);
        return new LlmTaskParser(client);
    }
}