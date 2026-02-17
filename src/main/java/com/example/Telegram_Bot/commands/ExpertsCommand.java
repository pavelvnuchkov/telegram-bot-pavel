package com.example.Telegram_Bot.commands;

import com.example.Telegram_Bot.events.MessageEvent;
import com.example.Telegram_Bot.services.LocalizationServices;
import com.example.Telegram_Bot.services.UserSessionService;
import com.example.Telegram_Bot.services.expert.Expert;
import com.example.Telegram_Bot.services.expert.ExpertService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

import java.util.ArrayList;
import java.util.List;

@Component
public class ExpertsCommand implements Command {

    public static final String EXPERT_PREFIX = "expert_";

    private final ApplicationEventPublisher eventPublisher;
    private final LocalizationServices localizationServices;
    private final ExpertService expertService;

    private final UserSessionService userSessionService;
    ;

    public ExpertsCommand(ApplicationEventPublisher eventPublisher, LocalizationServices localizationServices, ExpertService expertService,
                          UserSessionService userSessionService) {
        this.eventPublisher = eventPublisher;
        this.localizationServices = localizationServices;
        this.expertService = expertService;
        this.userSessionService = userSessionService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }
        long chatId = update.getMessage().getChatId();
        String localizeMessage = localizationServices.getLocalizeMessage(chatId, "menu.expert");
        return update.getMessage().getText().equals(localizeMessage);
    }

    @Override
    public void handle(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            long chatId = update.getMessage().getChatId();
            List<Expert> experts = expertService.listExperts(userSessionService.getLocale(chatId));
            List<String> nameExpert = experts.stream().map(Expert::getFullName).toList();
            List<String> expertId = experts.stream().map(Expert::getId).toList();

            String localizeMessage = localizationServices.getLocalizeMessage(chatId, "ask.expert.select");
            SendMessage message = SendMessage
                    .builder()
                    .chatId(chatId)
                    .text(localizeMessage)
                    .replyMarkup(expertsInline(nameExpert, expertId))
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, message));
        }
    }

    private ReplyKeyboard expertsInline(List<String> nameExpert, List<String> expertId) {
        List<InlineKeyboardRow> rows = new ArrayList<>();
        for (int i = 0; i < nameExpert.size(); i++) {
            rows.add(new InlineKeyboardRow(InlineKeyboardButton.builder()
                    .text(nameExpert.get(i))
                    .callbackData(EXPERT_PREFIX + expertId.get(i))
                    .build()));
        }
        return InlineKeyboardMarkup.builder()
                .keyboard(rows)
                .build();
    }

    @Override
    public String getCommand() {
        return CommandName.EXPERTS.getName();
    }
}
