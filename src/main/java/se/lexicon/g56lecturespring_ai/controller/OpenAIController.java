package se.lexicon.g56lecturespring_ai.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import se.lexicon.g56lecturespring_ai.service.OpenAIService;

@RestController
@RequestMapping("/api/chat")
public class OpenAIController {

    public final OpenAIService openAIService;


    public OpenAIController(OpenAIService openAIService) {
        this.openAIService = openAIService;
    }


    @GetMapping
    public String Welcome(){
        return "Welcome to OpenAI Chat API!";
    }

    @GetMapping("/message")
    public String ask(@RequestParam String question){
        return openAIService.processSimpleChatQuery(question);
    }


}
