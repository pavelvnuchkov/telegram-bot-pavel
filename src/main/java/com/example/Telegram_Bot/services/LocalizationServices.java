package com.example.Telegram_Bot.services;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class LocalizationServices {

    private final UserSessionService userSessionService;

    private final MessageSource messageSource;

    public LocalizationServices(UserSessionService userSessionService,
                                MessageSource messageSource) {
        this.userSessionService = userSessionService;
        this.messageSource = messageSource;
    }

    public String getLocalizeMessage(Long chatId, String key, Object... args) {
        Locale locale = userSessionService.getLocale(chatId);
        return messageSource.getMessage(key, args, locale);
    }

    public String getLocalizeMessage(String key, Locale locale, Object... args) {
        return messageSource.getMessage(key, args, locale);
    }
}
