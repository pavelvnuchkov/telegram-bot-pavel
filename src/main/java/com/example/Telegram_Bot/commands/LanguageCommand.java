package com.example.Telegram_Bot.commands;

import com.example.Telegram_Bot.events.MessageEvent;
import com.example.Telegram_Bot.services.LocalizationServices;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.ArrayList;
import java.util.List;

@Component
public class LanguageCommand implements Command {

    public static final String LANG_RU = "lang_ru";
    public static final String LANG_EN = "lang_en";

    private final ApplicationEventPublisher eventPublisher;

    private final LocalizationServices localizationServices;

    public LanguageCommand(ApplicationEventPublisher eventPublisher,
                           LocalizationServices localizationServices) {
        this.eventPublisher = eventPublisher;
        this.localizationServices = localizationServices;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }
        long chatId = update.getMessage().getChatId();
        String localizeMessage = localizationServices.getLocalizeMessage(chatId, "menu.language");
        return update.getMessage().getText().equals(localizeMessage);
    }

    @Override
    public void handle(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            long chatId = update.getMessage().getChatId();
            String localizeMessage = localizationServices.getLocalizeMessage(chatId, "language.select");
            SendMessage message = SendMessage // Create a message object
                    .builder()
                    .chatId(chatId)
                    .replyMarkup(languageInline(chatId))
                    .text(localizeMessage)
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, message));
        }
    }

    private ReplyKeyboard languageInline(Long chatId) {
        List<InlineKeyboardRow> rows = new ArrayList<>();
        rows.add(new InlineKeyboardRow(InlineKeyboardButton.builder()
                .text(localizationServices.getLocalizeMessage(chatId, "language.ru"))
                .callbackData(LANG_RU)
                .build()));
        rows.add(new InlineKeyboardRow(InlineKeyboardButton.builder()
                .text(localizationServices.getLocalizeMessage(chatId, "language.en"))
                .callbackData(LANG_EN)
                .build()));
        return InlineKeyboardMarkup.builder()
                .keyboard(rows)
                .build();
    }

    @Override
    public String getCommand() {
        return CommandName.LANGUAGE.getName();
    }
}
