package com.example.Telegram_Bot.config;

import com.example.Telegram_Bot.MainBot;
import liquibase.integration.spring.SpringLiquibase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import javax.sql.DataSource;

@Configuration
public class TelegramConfig {

    @Bean
    public TelegramClient telegramClient(MainBot mainBot) {
        return new OkHttpTelegramClient(mainBot.getBotToken());
    }

    @Bean
    public SpringLiquibase liquibase(DataSource dataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setChangeLog("classpath:db/changelog/db.changelog-master.xml");
        liquibase.setShouldRun(true);
        liquibase.setDropFirst(false); // Не удалять данные при старте
        return liquibase;
    }
}
