package com.example.Telegram_Bot.config;

import com.example.Telegram_Bot.MainBot;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.time.Duration;

@Configuration
public class TelegramConfig {

    @Value("${spring.ai.ollama.base-url}")
    private String aiUrl;

    @Bean
    public TelegramClient telegramClient(MainBot mainBot) {
        return new OkHttpTelegramClient(mainBot.getBotToken());
    }

    @Bean
    @Primary  // Этот бин будет использоваться для всех RestClient
    public RestClient.Builder restClientBuilder() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(30));
        requestFactory.setReadTimeout(Duration.ofSeconds(120));
        requestFactory.setConnectTimeout(Duration.ofSeconds(30));

        return RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl(aiUrl);
    }

    @Bean
    public OllamaApi ollamaApi(RestClient.Builder restClientBuilder) {
        // Spring AI сам создаст OllamaApi с нашим кастомным RestClient
        return OllamaApi.builder()
                .baseUrl(aiUrl)
                .restClientBuilder(restClientBuilder)
                .build();
    }

    @Bean
    public OllamaChatModel ollamaChatModel(OllamaApi ollamaApi) {
        return OllamaChatModel.builder()
                .ollamaApi(ollamaApi)
                .defaultOptions(OllamaChatOptions.builder()
                        .model("qwen2.5:3b-instruct-q4_K_M")
                        .temperature(0.7)
                        .numPredict(256)
                        .build())
                .build();
    }


}
