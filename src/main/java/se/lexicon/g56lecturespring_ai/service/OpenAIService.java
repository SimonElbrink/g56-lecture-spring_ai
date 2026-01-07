package se.lexicon.g56lecturespring_ai.service;


public interface OpenAIService {

    String processSimpleChatQuery(final String question);

    String chatMemory(String question, String conversationId);
}
