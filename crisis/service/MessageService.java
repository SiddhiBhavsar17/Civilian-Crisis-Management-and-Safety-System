package com.crisis.service;

import com.crisis.dao.EmergencyContactDao;
import com.crisis.dao.MessageDao;
import com.crisis.model.EmergencyContact;
import com.crisis.model.Message;

import java.util.List;

/**
 * Service for emergency communication.
 */
public class MessageService {
    private final MessageDao messageDao = new MessageDao();
    private final EmergencyContactDao contactDao = new EmergencyContactDao();

    public List<Message> getMessagesByUser(int userId) {
        return messageDao.findBySenderId(userId);
    }

    public List<EmergencyContact> getContactsForUser(int userId) {
        return contactDao.findByUserId(userId);
    }

    public boolean sendMessage(Message message) {
        message.setStatus(Message.Status.SENT);
        return messageDao.create(message);
    }

    public boolean addContact(EmergencyContact contact) {
        return contactDao.create(contact);
    }

    public boolean removeContact(int contactId) {
        return contactDao.delete(contactId);
    }
}
