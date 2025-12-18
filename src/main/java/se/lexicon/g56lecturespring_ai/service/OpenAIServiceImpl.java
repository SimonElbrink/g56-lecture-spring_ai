package se.lexicon.g56lecturespring_ai.service;

import lombok.val;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.image.ImageGeneration;
import org.springframework.ai.image.ImageOptions;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
public class OpenAIServiceImpl implements OpenAIService {

    private final OpenAiChatModel openAiChatModel;

    private final OpenAiImageModel openAiImageModel;

    public OpenAIServiceImpl(OpenAiChatModel openAiChatModel, OpenAiImageModel openAiImageModel) {
        this.openAiChatModel = openAiChatModel;
        this.openAiImageModel = openAiImageModel;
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


    @Override
    public String processImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or Empty");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("File must be an image");
        }

        Media media = Media.builder()
                .data(file.getResource())
                .mimeType(MimeTypeUtils.IMAGE_PNG)
                .build();

        SystemMessage systemMessage = SystemMessage.builder()
                .text("You are a helpful assistant that describes the contents of an image.")
                .build();

        UserMessage userMessage = UserMessage.builder()
                .text("Explain what do you see on this picture?")
                .media(media)
                .build();

        Prompt prompt = Prompt.builder()
                .messages(systemMessage, userMessage)
                .chatOptions(ChatOptions.builder()
                        .model("gpt-4.1-mini")
                        .temperature(0.3)
                        .build())
                .build();

        ChatResponse chatResponse = openAiChatModel.call(prompt);

        Generation result = chatResponse.getResult();

        return result != null ? result.getOutput().getText() : "No description generated";
    }

    @Override
    public String generateImageAndReturnUrl(String query) {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }

        System.out.println("query = " + query);

        String systemInstructionTemplate = String.format("""
                Create a highly detailed, professional image following these specifications:
                Subject: %s
                Technical Guidelines:
                - Avoid text or writing in the image
                - Ensure family-friendly content
                - Focus on clear, sharp details
                - Use balanced color composition
                """, query);

        ImageOptions imageOptions = OpenAiImageOptions.builder()
                .model("dall-e-3")
                .quality("hd")
                .N(1)
                .responseFormat("url")
                .build();

        ImagePrompt imagePrompt = new ImagePrompt(systemInstructionTemplate, imageOptions);
        ImageResponse imageResponse = openAiImageModel.call(imagePrompt);
        List<ImageGeneration> images = imageResponse.getResults();
        ImageGeneration firstImage = images.get(0);

        String strURL = firstImage.getOutput().getUrl();



        //Not recommended in production!
        try (InputStream in = URI.create(strURL).toURL().openStream()) {
            Files.copy(in, Paths.get("generated_image_" + System.currentTimeMillis() + ".png"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return strURL;
    }

}
