package ru.tsustudent.nlplab6.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.tsustudent.nlplab6.dto.request.MessageRequest;
import ru.tsustudent.nlplab6.dto.response.MessageResponse;
import ru.tsustudent.nlplab6.model.enums.MessageRole;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessagePersistenceService persistenceService;
    private final AiService aiService;

    public MessageResponse sendMessage(UUID chatId, MessageRequest request) {
        String content = request.content().strip();

        persistenceService.saveMessage(chatId, content, MessageRole.USER);
        String answer = aiService.generateResponse(chatId, content);

        return persistenceService.saveMessage(chatId, answer, MessageRole.ASSISTANT);
    }

    public List<MessageResponse> getMessages(UUID chatId) {

        return persistenceService.getMessages(chatId);
    }
}
