package com.cosmosboard.gohealth.repository;

import com.cosmosboard.gohealth.entity.Message;
import com.cosmosboard.gohealth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, String> {

    List<Message> findAllByFrom(User user);

    List<Message> findAllByTo(User user);

    List<Message> findAllByFromAndToOrToAndFrom(User from, User to, User to2, User from2);
}
