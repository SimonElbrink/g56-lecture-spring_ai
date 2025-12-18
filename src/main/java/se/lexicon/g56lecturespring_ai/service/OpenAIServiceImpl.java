package se.lexicon.g56lecturespring_ai.service;

import lombok.val;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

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

    @Override
    public Flux<String> processSimpleChatQueryWithStream(String question) {
        if (question == null || question.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }

        try {
            IO.println("Question:" + question);

            return openAiChatModel.stream(question);
        } catch (Exception e) {
            throw new RuntimeException("Failed to process chat query", e);
        }
    }

    @Override
    public String processSimpleChatQueryWithContext(String question) {

        if (question == null || question.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }

        try {

        UserMessage userMessage = UserMessage.builder()
                .text(question)
                .build();

        SystemMessage systemMessage = SystemMessage.builder()
                .text("You are an AI assistant named LEXBOT.")
                .build();

        Prompt prompt = Prompt.builder()

                .messages(userMessage, systemMessage)
                .chatOptions(ChatOptions.builder()
                        .model("gpt-4.1-mini")
                        .temperature(0.3)
                        .build())

                .build();

        ChatResponse chatResponse = openAiChatModel.call(prompt);

            return chatResponse.getResults() != null ? chatResponse.getResult().getOutput().getText() : "No Response Generated";

        } catch (Exception e) {
            throw new RuntimeException("Filed to process chat Query", e);
        }
    }





}
