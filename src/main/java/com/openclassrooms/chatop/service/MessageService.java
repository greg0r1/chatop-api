package com.openclassrooms.chatop.service;

import com.openclassrooms.chatop.dto.MessageRequest;
import com.openclassrooms.chatop.exception.RentalNotFoundException;
import com.openclassrooms.chatop.model.Message;
import com.openclassrooms.chatop.repository.MessageRepository;
import com.openclassrooms.chatop.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic related to messages.
 */
@Service
public class MessageService {
    private final MessageRepository messageRepository;
    private final RentalRepository rentalRepository;

    public MessageService(MessageRepository messageRepository, RentalRepository rentalRepository) {
        this.messageRepository = messageRepository;
        this.rentalRepository = rentalRepository;
    }

    /**
     * Saves a message sent by a user about a rental.
     *
     * @param request the identifier of the rental the message is about and the content of the message
     * @param userId  the identifier of the sender
     * @throws RentalNotFoundException if no rental has this identifier
     */
    @Transactional
    public void postMessage(MessageRequest request, int userId) {
        if (!rentalRepository.existsById(request.rentalId())) {
            throw new RentalNotFoundException();
        }
        Message message = new Message();
        message.setRentalId(request.rentalId());
        message.setUserId(userId);
        message.setMessage(request.message());
        messageRepository.save(message);
    }
}
