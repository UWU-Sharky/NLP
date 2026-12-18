package ru.tsustudent.nlplab6.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.tsustudent.nlplab6.dto.request.ChatRequest;
import ru.tsustudent.nlplab6.dto.response.ChatResponse;
import ru.tsustudent.nlplab6.exception.ChatNotFoundException;
import ru.tsustudent.nlplab6.mapper.ChatMapper;
import ru.tsustudent.nlplab6.model.Chat;
import ru.tsustudent.nlplab6.repository.ChatRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRepository chatRepository;

    @Transactional
    public ChatResponse createChat(ChatRequest request) {
        Chat chat = new Chat(request.title().strip());
        Chat savedChat = chatRepository.saveAndFlush(chat);
        return ChatMapper.toResponse(savedChat);
    }

    @Transactional(readOnly = true)
    public List<ChatResponse> getAllChats()
    {
        return chatRepository.findAllByOrderByUpdatedAtDesc().stream().map(ChatMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ChatResponse getChatById(UUID id) {
        Chat chat = findChatById(id);
        return ChatMapper.toResponse(chat);
    }

    @Transactional
    public ChatResponse renameChat(UUID id, ChatRequest request) {
        Chat chat = findChatById(id);
        chat.setTitle(request.title().strip());
        chatRepository.flush();
        return ChatMapper.toResponse(chat);
    }

    @Transactional
    public void deleteChat(UUID id) {
        Chat chat = findChatById(id);
        chatRepository.delete(chat);
    }

    private Chat findChatById(UUID id) {
        return chatRepository.findById(id).orElseThrow(() -> new ChatNotFoundException(id));
    }
}
