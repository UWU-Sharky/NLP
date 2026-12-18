package ru.tsustudent.nlplab6.dto.request;

import jakarta.validation.constraints.NotBlank;

public record MessageRequest(
        @NotBlank(message = "Сообщение не может быть пустым")
        String content
) {
}
