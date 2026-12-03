package parser;

import java.io.IOException;

public class FakeLlmClient implements LlmClient {
    private final String reply;

    public FakeLlmClient(String reply) {
        this.reply = reply;
    }

    @Override
    public String send(String prompt) throws IOException {
        return reply;
    }
}