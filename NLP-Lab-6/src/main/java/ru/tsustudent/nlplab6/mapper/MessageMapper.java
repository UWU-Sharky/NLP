package ru.tsustudent.nlplab6.mapper;

import ru.tsustudent.nlplab6.dto.response.MessageResponse;
import ru.tsustudent.nlplab6.model.Message;

public final class MessageMapper {
    private MessageMapper() {
    }

    public static MessageResponse toResponse(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getContent(),
                message.getRole(),
                message.getCreatedAt()
        );
    }
}
