package com.example.Telegram_Bot.services.expert;

import com.example.Telegram_Bot.services.LocalizationServices;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ExpertService {
    private static final List<String> LIST_EXPERTS = Arrays.asList("pavel-vnuchkov", "katia-vnuchkova");

    private final Map<String, Expert> expertsByLocale = new ConcurrentHashMap<>();
    private final LocalizationServices localizationServices;

    public ExpertService(LocalizationServices localizationServices) {
        this.localizationServices = localizationServices;
        initializerExperts();
    }

    private void initializerExperts() {
        for (Locale locale : Arrays.asList(new Locale("ru"), new Locale("en"))) {
            for (String expertId : LIST_EXPERTS) {
                createExpertFromMessage(expertId, locale);
            }
        }
    }

    private Expert createExpertFromMessage(String expertId, Locale locale) {

        try {
            String fullNameKey = "expert." + expertId + ".fullName";
            String bioKey = "expert." + expertId + ".bio";
            String contactsKey = "expert." + expertId + ".contacts";
            String personaPromptKey = "expert." + expertId + ".personaPrompt";

            String fullName = localizationServices.getLocalizeMessage(fullNameKey, locale);
            String bio = localizationServices.getLocalizeMessage(bioKey, locale);
            String contacts = localizationServices.getLocalizeMessage(contactsKey, locale);
            String personaPrompt = localizationServices.getLocalizeMessage(personaPromptKey, locale);

            Expert expert = new Expert(expertId, fullName, bio, contacts, personaPrompt);
            String cacheKey = locale + "_" + expertId;
            expertsByLocale.put(cacheKey, expert);
            return expert;
        } catch (Exception ex) {
            throw new RuntimeException("Failed to load expert " + expertId + " for locale " + locale,  ex);
        }
    }

    public List<Expert> listExperts(Locale locale) {
        return LIST_EXPERTS.stream().map(x -> getExpertById(x, locale)).toList();
    }

    public Expert getExpertById(String id, Locale locale) {
        String cacheKey = locale.toLanguageTag() + "_" + id;
        return expertsByLocale.computeIfAbsent(cacheKey, ex -> createExpertFromMessage(id, locale));
    }

}
