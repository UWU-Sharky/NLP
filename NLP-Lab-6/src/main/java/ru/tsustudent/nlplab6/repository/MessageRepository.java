package ru.tsustudent.nlplab6.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.tsustudent.nlplab6.model.Message;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    List<Message> findByChat_IdOrderByCreatedAtAsc(UUID chatId);
    List<Message> findTop10ByChat_IdOrderByCreatedAtDesc(UUID chatId);
}
