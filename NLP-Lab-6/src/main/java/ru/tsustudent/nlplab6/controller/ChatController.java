package ru.tsustudent.nlplab6.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.tsustudent.nlplab6.dto.request.ChatRequest;
import ru.tsustudent.nlplab6.dto.response.ChatResponse;
import ru.tsustudent.nlplab6.service.ChatService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chatService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatResponse createChat(@Valid @RequestBody ChatRequest request) {
        return chatService.createChat(request);
    }

    @GetMapping
    public List<ChatResponse> getAllChats() {
        return chatService.getAllChats();
    }

    @GetMapping("/{id}")
    public ChatResponse getChatById(@PathVariable UUID id) {
        return chatService.getChatById(id);
    }

    @PatchMapping("/{id}")
    public ChatResponse renameChat(@PathVariable UUID id, @Valid @RequestBody ChatRequest request) {
        return chatService.renameChat(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteChat(@PathVariable UUID id) {
        chatService.deleteChat(id);
    }
}