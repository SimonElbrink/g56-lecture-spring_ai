package se.lexicon.g56lecturespring_ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChatClientService {

    private final ChatClient chatClient;

    @Autowired
    public ChatClientService(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .build();
    }



    public String chatMemory(String question, String conversationId){

        try {
            ChatResponse chatResponse = this.chatClient.prompt()
                    .user(question)
                    .system("You are a helpful assistant.")
                    .options(OpenAiChatOptions.builder()
                            .temperature(0.2)
                            .maxTokens(500)
                            .build())
                    .advisors(
                            advisorSpec -> advisorSpec.param(
                                    ChatMemory.CONVERSATION_ID, conversationId))
                    .call()
                    .chatResponse();


            Generation result = null;
            if (chatResponse != null) {
                result = chatResponse.getResult();
            }

            return result != null ? result.getOutput().getText() : "No response generated";
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate chat response",e);
        }

    }

}
