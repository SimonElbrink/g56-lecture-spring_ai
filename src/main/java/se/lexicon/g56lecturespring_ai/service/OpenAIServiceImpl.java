package se.lexicon.g56lecturespring_ai.service;

import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

@Service
public class OpenAIServiceImpl implements OpenAIService {

    private final OpenAiChatModel openAiChatModel;

    public OpenAIServiceImpl(OpenAiChatModel openAiChatModel) {
        this.openAiChatModel = openAiChatModel;
    }

    @Override
    public String processSimpleChatQuery(String question) {
        if (question == null || question.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }

        try {
            IO.println("Question:" + question);

            return openAiChatModel.call(question);
        } catch (Exception e) {
            throw new RuntimeException("Failed to process chat query", e);
        }
    }


}
