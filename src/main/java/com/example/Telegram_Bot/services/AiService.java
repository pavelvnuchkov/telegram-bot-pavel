package com.example.Telegram_Bot.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AiService {

    private final ChatClient chatClient;

    private final LocalizationServices localizationServices;

    public AiService(OllamaChatModel ollamaChatModel,
                     LocalizationServices localizationServices) {
        this.chatClient = ChatClient.builder(ollamaChatModel).build();
        this.localizationServices = localizationServices;
    }

    public String answerQuestion(String promptExpert, String question, Locale locale) {
        String systemPrompt = localizationServices.getLocalizeMessage("ai.system.prompt", locale);
        return chatClient
                .prompt()
                .system(promptExpert + systemPrompt)
                .user(question)
                .call()
                .content();
    }
}
