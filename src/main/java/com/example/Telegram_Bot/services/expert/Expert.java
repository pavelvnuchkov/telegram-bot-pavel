package com.example.Telegram_Bot.services.expert;

public class Expert {

    private final String id;
    private final String fullName;
    private final String bio;
    private final String contacts;
    private final String personalPrompt;

    public Expert(String id, String fullName, String bio, String contacts, String personalPrompt) {
        this.id = id;
        this.fullName = fullName;
        this.bio = bio;
        this.contacts = contacts;
        this.personalPrompt = personalPrompt;
    }

    @Override
    public String toString() {
        return "%s, %s, %s".formatted(fullName, bio, contacts);
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getBio() {
        return bio;
    }

    public String getContacts() {
        return contacts;
    }

    public String getPersonalPrompt() {
        return personalPrompt;
    }
}
