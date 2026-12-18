package ru.tsustudent.nlplab6.exception;

import java.util.UUID;

public class ChatNotFoundException extends RuntimeException {
    public ChatNotFoundException(UUID id) {
        super("Чат с индетефикатором "+id+" не найден");
    }
}
