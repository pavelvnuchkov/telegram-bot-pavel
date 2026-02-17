package com.example.Telegram_Bot.commands;

public enum CommandName {
    ABOUT("ABOUT_COMMAND"),
    LANGUAGE("LANGUAGE_COMMAND"),
    START("START_COMMAND"),
    EXPERTS("EXPERTS_COMMAND"),
    ASK_EXPERT_COMMAND("ASK_EXPERT_COMMAND");

    private final String name;

    CommandName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
