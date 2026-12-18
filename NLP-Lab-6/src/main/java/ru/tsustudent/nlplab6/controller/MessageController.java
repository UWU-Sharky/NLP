package ru.tsustudent.nlplab6.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.tsustudent.nlplab6.dto.request.MessageRequest;
import ru.tsustudent.nlplab6.dto.response.MessageResponse;
import ru.tsustudent.nlplab6.service.MessageService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chats/{chatId}/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse sendMessage(@PathVariable UUID chatId, @Valid @RequestBody MessageRequest request) {
        return messageService.sendMessage(chatId, request);
    }

    @GetMapping
    public List<MessageResponse> getMessages(@PathVariable UUID chatId) {
        return messageService.getMessages(chatId);
    }
}