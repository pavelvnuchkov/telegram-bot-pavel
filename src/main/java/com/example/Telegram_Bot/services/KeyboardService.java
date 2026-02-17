package com.example.Telegram_Bot.services;

import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.ArrayList;
import java.util.List;

@Service
public class KeyboardService {

    private final LocalizationServices localizationServices;

    public KeyboardService(LocalizationServices localizationServices) {
        this.localizationServices = localizationServices;
    }

    public ReplyKeyboard mainMenu(Long chatId) {
        List<KeyboardRow> keyboard = new ArrayList<>();
        KeyboardRow row1 = new KeyboardRow();
        row1.add(localizationServices.getLocalizeMessage(chatId, "menu.about"));
        keyboard.add(row1);
        KeyboardRow row2 = new KeyboardRow();
        row2.add(localizationServices.getLocalizeMessage(chatId, "menu.language"));
        keyboard.add(row2);
        KeyboardRow row3 = new KeyboardRow();
        row3.add(localizationServices.getLocalizeMessage(chatId, "menu.expert"));
        keyboard.add(row3);
        ReplyKeyboardMarkup keyboardMarkup = new ReplyKeyboardMarkup(keyboard);
        keyboardMarkup.setResizeKeyboard(true);
        keyboardMarkup.setOneTimeKeyboard(false);
        return keyboardMarkup;
    }
}
