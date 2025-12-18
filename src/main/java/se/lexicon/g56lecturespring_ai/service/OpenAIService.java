package se.lexicon.g56lecturespring_ai.service;

import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

public interface OpenAIService {

    String processSimpleChatQuery(final String question);

    Flux<String> processSimpleChatQueryWithStream(String question);

    String processSimpleChatQueryWithContext(final String question);


    String processImage(MultipartFile file);

    String generateImageAndReturnUrl(String query);
}
