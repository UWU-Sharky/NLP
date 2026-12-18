package ru.tsustudent.nlplab6.dto.response;

import ru.tsustudent.nlplab6.model.enums.MessageRole;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record MessageResponse(

        UUID id,
        String content,
        MessageRole role,
        LocalDateTime createdAt
) {
}
