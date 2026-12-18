package ru.tsustudent.nlplab6.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "Название чата не может быть пустым!")
        @Size(max = 255, message = "Максимальная длина названия - 255 символов")
        String title
) {
}
