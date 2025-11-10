package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.Message;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageRepository messageRepository;

    /**
     * Retrieve a list of messages sent by a specific user.
     *
     * @param user User
     * @return A list of messages
     */
    public List<Message> findAllByFrom(User user) {
        return messageRepository.findAllByFrom(user);
    }

    /**
     * Retrieve a list of messages received by a specific user.
     *
     * @param user User
     * @return A list of messages
     */
    public List<Message> findAllByTo(User user) {
        return messageRepository.findAllByTo(user);
    }

    /**
     * Save a message to the database.
     *
     * @param message Message
     * @return message
     */
    public Message save(Message message) {
        return messageRepository.save(message);
    }

    /**
     * Find messages sent between two users. The messages can be sent from 'from' to 'to' or from 'to' to 'from',
     * allowing bidirectional message retrieval.
     *
     * @param from  The sender of the message
     * @param to    The recipient of the message
     * @param to2   Another recipient of the message (optional)
     * @param from2 Another sender of the message (optional)
     * @return A list of messages between the specified users
     */
    public List<Message> findAllByFromAndToOrToAndFrom(User from, User to, User to2, User from2) {
        return messageRepository.findAllByFromAndToOrToAndFrom(from, to, from2, to2);
    }
}