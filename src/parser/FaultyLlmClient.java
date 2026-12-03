package parser;

import java.io.IOException;

public class FaultyLlmClient implements LlmClient {
    private final boolean shouldThrow;
    private final String badReply;

    public FaultyLlmClient(boolean shouldThrow, String badReply) {
        this.shouldThrow = shouldThrow;
        this.badReply = badReply;
    }

    @Override
    public String send(String prompt) throws IOException {
        if (shouldThrow) {
            throw new IOException("Simulated network failure");
        }
        return badReply;
    }
}