package ru.tsustudent.nlplab6.service.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import ru.tsustudent.nlplab6.service.AiService;

import java.util.List;
import java.util.UUID;

@Service
@Profile("mock")
public class MockService implements AiService {
    @Override
    public String generateResponse(UUID chatId, String message) {
        return "Тестовый ответ нейросети на сообщение" + message;
    }

}
