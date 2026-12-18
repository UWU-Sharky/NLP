package ru.tsustudent.nlplab6.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.tsustudent.nlplab6.model.Chat;

import java.util.List;
import java.util.UUID;

public interface ChatRepository extends JpaRepository<Chat, UUID> {
    List<Chat> findAllByOrderByUpdatedAtDesc();
}
