package com.example.Telegram_Bot.commands;

import com.example.Telegram_Bot.events.MessageEvent;
import com.example.Telegram_Bot.model.UserState;
import com.example.Telegram_Bot.services.LocalizationServices;
import com.example.Telegram_Bot.services.MessageTrackerService;
import com.example.Telegram_Bot.services.UserSessionService;
import com.example.Telegram_Bot.services.expert.Expert;
import com.example.Telegram_Bot.services.expert.ExpertService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class ExpertsCallbackCommand implements Command {
    private final ApplicationEventPublisher eventPublisher;

    private final LocalizationServices localizationServices;

    private final UserSessionService userSessionService;

    private final MessageTrackerService messageTrackerService;

    private final ExpertService expertService;

    public ExpertsCallbackCommand(ApplicationEventPublisher eventPublisher,
                                  LocalizationServices localizationServices,
                                  UserSessionService userSessionService,
                                  MessageTrackerService messageTrackerService,
                                  ExpertService expertService) {
        this.eventPublisher = eventPublisher;
        this.localizationServices = localizationServices;
        this.userSessionService = userSessionService;
        this.messageTrackerService = messageTrackerService;
        this.expertService = expertService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) {
            return false;
        }
        String callbackDate = update.getCallbackQuery().getData();
        return callbackDate.startsWith(ExpertsCommand.EXPERT_PREFIX);
    }

    @Override
    public void handle(Update update) {
        long chatId = update.getCallbackQuery().getMessage().getChatId();
        String callbackDate = update.getCallbackQuery().getData();
        messageTrackerService.deleteLastMessage(chatId);
        String expertId = callbackDate.substring(ExpertsCommand.EXPERT_PREFIX.length());
        userSessionService.setSelectedExpertId(chatId, expertId);
        userSessionService.setUserState(chatId, UserState.WAITING_FOR_EXPERT_QUESTION);
        Expert expert = expertService.getExpertById(expertId, userSessionService.getLocale(chatId));
        String localizeMessage = localizationServices.getLocalizeMessage(chatId, "ask.expert.selected", expert);
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(localizeMessage)
                .build();
        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    @Override
    public String getCommand() {
        return CommandName.EXPERTS.getName() + "_SELECT_CALLBACK";
    }
}

