package ru.tsustudent.nlplab6.mapper;

import ru.tsustudent.nlplab6.dto.response.ChatResponse;
import ru.tsustudent.nlplab6.model.Chat;

public final class ChatMapper {
    private ChatMapper() {
    }

    public static ChatResponse toResponse(Chat chat)
    {
        return new ChatResponse(
                chat.getId(),
                chat.getTitle(),
                chat.getCreatedAt(),
                chat.getUpdatedAt()
        );
    }
}
