package ru.tsustudent.nlplab6.service;

import java.util.UUID;

public interface AiService {
    String generateResponse(UUID chatId, String message);
}
