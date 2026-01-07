package se.lexicon.g56lecturespring_ai.service;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

@Service
public class OpenAIServiceImpl implements OpenAIService {

    private final OpenAiChatModel openAiChatModel;
    private final ChatMemory chatMemory;

    public OpenAIServiceImpl(OpenAiChatModel openAiChatModel, ChatMemory chatMemory) {
        this.openAiChatModel = openAiChatModel;
        this.chatMemory = chatMemory;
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
    public String chatMemory(String question, String conversationId) {

        if (question == null || question.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }

        if (conversationId == null || conversationId.trim().isEmpty()) {
            throw new IllegalArgumentException("conversation ID cannot be null or empty");
        }

        IO.println("Question:" + question);
        IO.println("Conversation ID:" + conversationId);
        IO.println("Chat Memory:" + chatMemory.get(conversationId));



        try {
            UserMessage userMessage = UserMessage.builder()
                    .text(question)
                    .build();

            chatMemory.add(conversationId, userMessage);



            Prompt prompt = Prompt.builder()
                    .messages(chatMemory.get(conversationId))
                    .chatOptions(OpenAiChatOptions.builder()
                            .model("gpt-4.1-mini")
                            .temperature(0.2)
                            .maxTokens(500)
                            .build()
                    )
                    .build();

            ChatResponse chatResponse = openAiChatModel.call(prompt);

            chatMemory.add(conversationId, chatResponse.getResult().getOutput());


            IO.println("### current memory size: " + chatMemory.get(conversationId).size());

            IO.println("### Messages in history");
            chatMemory.get(conversationId).forEach(msg -> IO.println("-> "+ msg.getText()));

            return chatResponse.getResult().getOutput().getText();



        } catch (Exception e) {
            throw new RuntimeException("Failed to process chat query", e);
        }
    }


}
