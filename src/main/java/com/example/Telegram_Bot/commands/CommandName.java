package com.example.Telegram_Bot.commands;

public enum CommandName {
    ABOUT("ABOUT_COMMAND"),
    LANGUAGE("LANGUAGE_COMMAND"),
    START("START_COMMAND");

    private final String name;

    CommandName(String name) {
        this.name = name;
    }

    /**
     * Возвращает значение поля name.
     * @return name тип: String
     */
    public String getName() {
        return name;
    }
}
