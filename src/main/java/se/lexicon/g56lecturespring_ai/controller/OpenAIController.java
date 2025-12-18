package se.lexicon.g56lecturespring_ai.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import se.lexicon.g56lecturespring_ai.service.OpenAIService;

import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/chat")
public class OpenAIController {

    public final OpenAIService openAIService;


    public OpenAIController(OpenAIService openAIService) {
        this.openAIService = openAIService;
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

    @GetMapping("/message/stream")
    public Flux<String> askWithStream(@RequestParam(required = true)
                                      @NotNull(message = "Question cannot be empty!")
                                      @NotBlank(message = "Question cannot be blank!")
                                      @Size(max = 200, message = "Question must not be over 200 characters!")
                                      String question) {

        IO.println("Question:" + question);
        return openAIService.processSimpleChatQueryWithStream(question);
    }

    @GetMapping("/message/context")
    public String askWithContext(@RequestParam(required = true)
                                 @NotNull(message = "Question cannot be empty!")
                                 @NotBlank(message = "Question cannot be blank!")
                                 @Size(max = 200, message = "Question must not be over 200 characters!")
                                 String question) {

        IO.println("Question:" + question);
        return openAIService.processSimpleChatQueryWithContext(question);
    }


    @PostMapping("/images/describe")
    public String askToProcessImage(@RequestParam(required = true)
                                    @NotNull(message = "File cannot be null")
                                    MultipartFile file) {
        return openAIService.processImage(file);
    }

    @GetMapping("/images/generate/url")
    public String generateImageAndReturnUrl(
            @RequestParam(required = true)
            @NotNull(message = "Query cannot be null")
            @NotBlank(message = "Query cannot be blank")
            @Size(max = 1000, message = "Query cannot exceed 1000 characters")
            String query) {
        return openAIService.generateImageAndReturnUrl(query);

    }


}
