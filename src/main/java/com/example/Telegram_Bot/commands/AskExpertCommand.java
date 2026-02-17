package com.example.Telegram_Bot.commands;

import com.example.Telegram_Bot.events.MessageEvent;
import com.example.Telegram_Bot.model.UserState;
import com.example.Telegram_Bot.model.repo.UserSessionRepository;
import com.example.Telegram_Bot.services.AiService;
import com.example.Telegram_Bot.services.LocalizationServices;
import com.example.Telegram_Bot.services.UserSessionService;
import com.example.Telegram_Bot.services.expert.Expert;
import com.example.Telegram_Bot.services.expert.ExpertService;
import org.springframework.boot.autoconfigure.task.TaskExecutionProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.List;
import java.util.Locale;

@Component
public class AskExpertCommand implements Command {

    private final ApplicationEventPublisher eventPublisher;

    private final LocalizationServices localizationServices;

    private final UserSessionService userSessionService;

    private final AiService aiService;

    private final TaskExecutionProperties taskExecutionProperties;

    private final UserSessionRepository userSessionRepository;

    private final ExpertService expertService;

    public AskExpertCommand(ApplicationEventPublisher eventPublisher,
                            LocalizationServices localizationServices,
                            UserSessionService userSessionService,
                            AiService aiService,
                            TaskExecutionProperties taskExecutionProperties,
                            UserSessionRepository userSessionRepository,
                            ExpertService expertService) {
        this.eventPublisher = eventPublisher;
        this.localizationServices = localizationServices;
        this.userSessionService = userSessionService;
        this.aiService = aiService;
        this.taskExecutionProperties = taskExecutionProperties;
        this.userSessionRepository = userSessionRepository;
        this.expertService = expertService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }
        Long chatId = update.getMessage().getChatId();
        UserState userState = userSessionService.getUserState(chatId);
        List<String> command = List.of("menu.about",
                "menu.language",
                "menu.start",
                "menu.expert");
        for (int i = 0; i < command.size(); i++) {
           if (update.getMessage().getText().equals(localizationServices.getLocalizeMessage(chatId, command.get(i)))) {
               return false;
           }
        }
        return update.getMessage().getText() != null && userState.equals(UserState.WAITING_FOR_EXPERT_QUESTION);
    }

    @Override
    public void handle(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            long chatId = update.getMessage().getChatId();
            Locale locale = userSessionService.getLocale(chatId);
            String question = update.getMessage().getText();
            String selectedExpert = userSessionService.getSelectedExpert(chatId);
            Expert expert = expertService.getExpertById(selectedExpert, locale);
            SendMessage message = SendMessage // Create a message object
                    .builder()
                    .chatId(chatId)
                    .text(aiService.answerQuestion(expert.getPersonalPrompt(), question, locale))
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, message));
        }
    }

    @Override
    public String getCommand() {
        return CommandName.ASK_EXPERT_COMMAND.getName();
    }
}
