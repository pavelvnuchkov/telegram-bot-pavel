package com.example.Telegram_Bot.commands;

import com.example.Telegram_Bot.events.MessageEvent;
import com.example.Telegram_Bot.services.LocalizationServices;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
public class AboutCommand implements Command {

    private final ApplicationEventPublisher eventPublisher;

    private final LocalizationServices localizationServices;

    public AboutCommand(ApplicationEventPublisher eventPublisher,
                        LocalizationServices localizationServices) {
        this.eventPublisher = eventPublisher;
        this.localizationServices = localizationServices;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }
        Long chatId = update.getMessage().getChatId();
        String localMessage = localizationServices.getLocalizeMessage(chatId, "menu.about");
        return update.getMessage().getText().equals(localMessage);
    }

    @Override
    public void handle(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            long chatId = update.getMessage().getChatId();
            String localizeMessage = localizationServices.getLocalizeMessage(chatId, "system.about");
            SendMessage message = SendMessage // Create a message object
                    .builder()
                    .chatId(chatId)
                    .text(localizeMessage)
                    .build();
                eventPublisher.publishEvent(new MessageEvent(this, message));
        }
    }

    @Override
    public String getCommand() {
        return CommandName.ABOUT.getName();
    }
}
