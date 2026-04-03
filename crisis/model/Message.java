package com.crisis.model;

import java.time.LocalDateTime;

/**
 * Emergency message - I am Safe, Need Help, etc.
 */
public class Message {
    public enum MessageType { I_AM_SAFE, NEED_HELP, SOS, CHECK_IN, CUSTOM }
    public enum Status { SENT, DELIVERED, PENDING }

    private int messageId;
    private int senderId;
    private MessageType messageType;
    private String content;
    private Integer recipientContactId;
    private Status status;
    private LocalDateTime sentAt;

    public Message() {}

    public int getMessageId() { return messageId; }
    public void setMessageId(int messageId) { this.messageId = messageId; }

    public int getSenderId() { return senderId; }
    public void setSenderId(int senderId) { this.senderId = senderId; }

    public MessageType getMessageType() { return messageType; }
    public void setMessageType(MessageType messageType) { this.messageType = messageType; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getRecipientContactId() { return recipientContactId; }
    public void setRecipientContactId(Integer recipientContactId) { this.recipientContactId = recipientContactId; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
}
