package com.example.Telegram_Bot.model.repo;

import com.example.Telegram_Bot.model.UserSession;
import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface UserSessionRepository extends ListCrudRepository<UserSession, Long> {
    Optional<UserSession> findByChatId(Long chatId);
}