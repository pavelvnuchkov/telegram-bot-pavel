package com.example.Telegram_Bot.events;

import org.springframework.context.ApplicationEvent;
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;

import java.io.Serializable;

public class MessageEvent extends ApplicationEvent {
    private final BotApiMethod<? extends Serializable> message;

    public MessageEvent(Object source, BotApiMethod<? extends Serializable> botApiMethod) {
        super(source);
        this.message = botApiMethod;
    }

    /**
     * Возвращает значение поля message.
     * @return message тип: Serializable>
     */
    public BotApiMethod<? extends Serializable> getMessage() {
        return message;
    }
}
