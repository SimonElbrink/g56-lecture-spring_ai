package se.lexicon.g56lecturespring_ai.config;


import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@Configurable
@ComponentScan("se.lexicon.*")
public class AppConfig {



    @Bean
    public ChatMemory chatMemory(){

        return MessageWindowChatMemory.builder()
                .maxMessages(10)
                .build();

    }

}
