package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.Message;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.repository.MessageRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for MessageService")
public class MessageServiceTest {
    @InjectMocks private MessageService messageService;

    @Mock private MessageRepository messageRepository;

    @Nested
    @DisplayName("Test class for findAllByFrom scenarios")
    class FindAllByFromTest {
        @Test
        void givenUser_whenFindAllByFrom_thenAssertBody() {
            // Given
            User user = Factory.createUser();
            Message message1 = Factory.createMessage();
            message1.setFrom(user);
            Message message2 = Factory.createMessage();
            message2.setFrom(user);
            List<Message> expectedMessages = List.of(message1, message2);

            when(messageRepository.findAllByFrom(user)).thenReturn(expectedMessages);

            // When
            List<Message> actualMessages = messageService.findAllByFrom(user);

            // Then
            assertEquals(expectedMessages.size(), actualMessages.size());
        }
    }

    @Nested
    @DisplayName("Test class for findAllByTo scenarios")
    class FindAllByToTest {
        @Test
        void givenUser_whenFindAllByTo_thenAssertBody() {
            // Given
            User user = Factory.createUser();
            Message message1 = Factory.createMessage();
            message1.setFrom(user);
            Message message2 = Factory.createMessage();
            message2.setFrom(user);
            List<Message> expectedMessages = List.of(message1, message2);

            when(messageRepository.findAllByTo(user)).thenReturn(expectedMessages);

            // When
            List<Message> actualMessages = messageService.findAllByTo(user);

            // Then
            assertEquals(expectedMessages.size(), actualMessages.size());
        }
    }

    @Nested
    @DisplayName("Test class for save scenarios")
    class SaveTest {
        @Test
        void givenMessage_whenSave_thenAssertBody() {
            // Given
            Message messageToSave = Factory.createMessage();

            when(messageRepository.save(messageToSave)).thenReturn(messageToSave);

            // When
            Message resultMessage = messageService.save(messageToSave);

            // Then
            assertNotNull(resultMessage);

            assertEquals(messageToSave, resultMessage);
            verify(messageRepository).save(messageToSave);
        }
    }

    @Nested
    @DisplayName("Test class for findAllByFromAndToOrToAndFrom scenarios")
    class FindAllByFromAndToOrToAndFromTest {
        @Test
        void givenFromAndToAndTo2AndFrom2_whenFindAllByFromAndToOrToAndFrom_thenAssertBody() {
            // Given
            User userFrom = Factory.createUser();
            User userTo = Factory.createUser();
            User userTo2 = Factory.createUser();
            User userFrom2 = Factory.createUser();
            Message message = Factory.createMessage();
            message.setFrom(userFrom);
            message.setTo(userTo);
            message.setContent("hello");

            Message message2 = Factory.createMessage();
            message.setFrom(userFrom2);
            message.setTo(userTo2);
            message.setContent("Hi");


            List<Message> messagesInRepository = new ArrayList<>();

            messagesInRepository.add(message2);
            messagesInRepository.add(message);

            when(messageRepository.findAllByFromAndToOrToAndFrom(
                    userFrom, userTo, userFrom2, userTo2
            )).thenReturn(messagesInRepository);

            // When
            List<Message> resultMessages = messageService.findAllByFromAndToOrToAndFrom(
                    userFrom, userTo, userTo2, userFrom2
            );

            // Then
            verify(messageRepository).findAllByFromAndToOrToAndFrom(
                    userFrom, userTo, userFrom2, userTo2
            );

            assertNotNull(resultMessages);
            assertFalse(resultMessages.isEmpty());
        }
    }
}
