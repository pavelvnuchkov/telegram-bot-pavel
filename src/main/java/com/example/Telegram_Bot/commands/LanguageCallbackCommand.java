package com.example.Telegram_Bot.commands;

import com.example.Telegram_Bot.events.MessageEvent;
import com.example.Telegram_Bot.services.KeyboardService;
import com.example.Telegram_Bot.services.LocalizationServices;
import com.example.Telegram_Bot.services.MessageTrackerService;
import com.example.Telegram_Bot.services.UserSessionService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import static com.example.Telegram_Bot.commands.LanguageCommand.LANG_EN;
import static com.example.Telegram_Bot.commands.LanguageCommand.LANG_RU;

@Component
public class LanguageCallbackCommand implements Command {

    private final ApplicationEventPublisher eventPublisher;

    private final LocalizationServices localizationServices;

    private final UserSessionService userSessionService;

    private final KeyboardService keyboardService;

    private final MessageTrackerService messageTrackerService;

    public LanguageCallbackCommand(ApplicationEventPublisher eventPublisher,
                                   LocalizationServices localizationServices,
                                   UserSessionService userSessionService,
                                   KeyboardService keyboardService,
                                   MessageTrackerService messageTrackerService) {
        this.eventPublisher = eventPublisher;
        this.localizationServices = localizationServices;
        this.userSessionService = userSessionService;
        this.keyboardService = keyboardService;
        this.messageTrackerService = messageTrackerService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) {
            return false;
        }
        String callbackDate = update.getCallbackQuery().getData();
        return callbackDate.equals(LANG_EN) || callbackDate.equals(LANG_RU);
    }

    @Override
    public void handle(Update update) {
        long chatId = update.getCallbackQuery().getMessage().getChatId();
        String callbackDate = update.getCallbackQuery().getData();
        if (callbackDate.equals(LANG_RU)) {
            userSessionService.setLocale(chatId, "ru");
        } else if (callbackDate.equals(LANG_EN)) {
            userSessionService.setLocale(chatId, "en");
        }
        messageTrackerService.deleteLastMessage(chatId);
        String localizeMessage = localizationServices.getLocalizeMessage(chatId, "language.switched");
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .replyMarkup(keyboardService.mainMenu(chatId))
                .text(localizeMessage)
                .build();
        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    @Override
    public String getCommand() {
        return CommandName.LANGUAGE.getName();
    }
}
