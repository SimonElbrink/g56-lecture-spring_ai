package se.lexicon.g56lecturespring_ai.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import se.lexicon.g56lecturespring_ai.service.ChatClientService;
import se.lexicon.g56lecturespring_ai.service.OpenAIService;

import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/chat")
public class OpenAIController {

    public final OpenAIService openAIService;
    public final ChatClientService chatClientService;


    public OpenAIController(OpenAIService openAIService, ChatClientService chatClientService) {
        this.openAIService = openAIService;
        this.chatClientService = chatClientService;
    }


    @GetMapping
    public String Welcome() {
        return "Welcome to OpenAI Chat API!";
    }

    @GetMapping("/message")
    public String ask(@RequestParam(required = true)
                      @NotNull(message = "Question cannot be empty!")
                      @NotBlank(message = "Question cannot be blank!")
                      @Size(max = 200, message = "Question must not be over 200 characters!")
                      String question) {

        return openAIService.processSimpleChatQuery(question);
    }


    @GetMapping("message/chat-memory")
    public String chatMemory(@RequestParam(required = true)
                             @NotNull(message = "Question cannot be empty!")
                             @NotBlank(message = "Question cannot be blank!")
                             @Size(max = 200, message = "Question must not be over 200 characters!")
                             String question,
                             @RequestParam(required = true)
                             @NotNull(message = "ConversationId cannot be empty!")
                             @NotBlank(message = "ConversationId cannot be blank!")
                             @Size(max = 200, message = "ConversationId must not be over 38 characters!")
                             String conversationId) {


        return openAIService.chatMemory(question, conversationId);
    }

    @GetMapping("message/new-chat-memory")
    public String newChatMemory(@RequestParam(required = true)
                             @NotNull(message = "Question cannot be empty!")
                             @NotBlank(message = "Question cannot be blank!")
                             @Size(max = 200, message = "Question must not be over 200 characters!")
                             String question,
                             @RequestParam(required = true)
                             @NotNull(message = "ConversationId cannot be empty!")
                             @NotBlank(message = "ConversationId cannot be blank!")
                             @Size(max = 200, message = "ConversationId must not be over 38 characters!")
                             String conversationId) {


        return chatClientService.chatMemory(question, conversationId);
    }




}
