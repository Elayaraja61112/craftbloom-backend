package com.foreverbloom.service;

import com.foreverbloom.dto.contact.ContactMessageRequest;
import com.foreverbloom.dto.contact.ContactMessageResponse;
import org.springframework.data.domain.Page;

public interface ContactMessageService {

    ContactMessageResponse submitMessage(ContactMessageRequest request);

    Page<ContactMessageResponse> getMessages(int page, int size);

    ContactMessageResponse getMessage(Long messageId);

    long getUnreadCount();

    ContactMessageResponse markRead(Long messageId, boolean read);

    ContactMessageResponse reply(Long messageId, String replyText);

    ContactMessageResponse archive(Long messageId);

    void deleteMessage(Long messageId);
}
