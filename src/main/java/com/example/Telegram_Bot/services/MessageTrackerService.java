package com.example.Telegram_Bot.services;

import com.example.Telegram_Bot.events.EventsListener;
import com.example.Telegram_Bot.events.MessageEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.support.DefaultLifecycleProcessor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MessageTrackerService {

    private final ApplicationEventPublisher eventPublisher;

    private final Map<Long, Integer> lastBootMessages = new ConcurrentHashMap<>();

    public MessageTrackerService(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void saveLastMessage(Long chatId, Integer messageId) {
        lastBootMessages.put(chatId, messageId);
    }

    public void deleteLastMessage(Long chatId) {
        Integer lastMessageId = lastBootMessages.get(chatId);
        if (lastMessageId != null) {
            DeleteMessage deleteMessage = DeleteMessage.builder()
                    .chatId(chatId)
                    .messageId(lastMessageId)
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, deleteMessage));
        }
    }
}
