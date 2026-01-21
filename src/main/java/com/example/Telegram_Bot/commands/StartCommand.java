package com.example.Telegram_Bot.commands;

import com.example.Telegram_Bot.events.MessageEvent;
import com.example.Telegram_Bot.services.KeyboardService;
import com.example.Telegram_Bot.services.LocalizationServices;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class StartCommand implements Command {

    private final ApplicationEventPublisher eventPublisher;

    private final LocalizationServices localizationServices;

    private final KeyboardService keyboardService;

    public StartCommand(ApplicationEventPublisher eventPublisher,
                        LocalizationServices localizationServices,
                        KeyboardService keyboardService) {
        this.eventPublisher = eventPublisher;
        this.localizationServices = localizationServices;
        this.keyboardService = keyboardService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }
        Long chatId = update.getMessage().getChatId();
        String localMessage = localizationServices.getLocalizeMessage(chatId, "menu.start");
        return update.getMessage().getText().equals(localMessage);
    }

    @Override
    public void handle(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            long chatId = update.getMessage().getChatId();
            String localizeMessage = localizationServices.getLocalizeMessage(chatId, "menu.welcome");

            SendMessage message = SendMessage // Create a message object
                    .builder()
                    .chatId(chatId)
                    .text(localizeMessage)
                    .replyMarkup(keyboardService.mainMenu(chatId))
                    .build();
                eventPublisher.publishEvent(new MessageEvent(this, message));
        }
    }

    @Override
    public String getCommand() {
        return CommandName.START.getName();
    }
}
