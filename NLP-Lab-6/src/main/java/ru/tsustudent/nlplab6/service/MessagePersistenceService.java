package ru.tsustudent.nlplab6.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.tsustudent.nlplab6.dto.response.MessageResponse;
import ru.tsustudent.nlplab6.exception.ChatNotFoundException;
import ru.tsustudent.nlplab6.mapper.MessageMapper;
import ru.tsustudent.nlplab6.model.Chat;
import ru.tsustudent.nlplab6.model.Message;
import ru.tsustudent.nlplab6.model.enums.MessageRole;
import ru.tsustudent.nlplab6.repository.ChatRepository;
import ru.tsustudent.nlplab6.repository.MessageRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessagePersistenceService {

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;

    @Transactional
    public MessageResponse saveMessage(UUID chatId, String content, MessageRole role) {
        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> new ChatNotFoundException(chatId));
        Message message = new Message(chat, content, role);
        chat.addMessage(message);
        chat.setUpdatedAt(LocalDateTime.now());
        Message savedMessage = messageRepository.saveAndFlush(message);
        return MessageMapper.toResponse(savedMessage);
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages(UUID chatId) {

        if (!chatRepository.existsById(chatId)) {
            throw new ChatNotFoundException(chatId);
        }

        return messageRepository.findByChat_IdOrderByCreatedAtAsc(chatId).stream().map(MessageMapper::toResponse).toList();
    }

}
