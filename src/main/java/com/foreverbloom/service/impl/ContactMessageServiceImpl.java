package com.foreverbloom.service.impl;

import com.foreverbloom.dto.contact.ContactMessageRequest;
import com.foreverbloom.dto.contact.ContactMessageResponse;
import com.foreverbloom.entity.ContactMessage;
import com.foreverbloom.exception.BadRequestException;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.ContactMessageRepository;
import com.foreverbloom.service.ContactMessageService;
import com.foreverbloom.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ContactMessageServiceImpl implements ContactMessageService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ContactMessageRepository contactMessageRepository;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional
    public ContactMessageResponse submitMessage(ContactMessageRequest request) {
        ContactMessage message = ContactMessage.builder()
                .name(request.name().trim())
                .email(request.email().trim().toLowerCase())
                .phone(request.phone() == null ? null : request.phone().trim())
                .subject(request.subject().trim())
                .body(request.body().trim())
                .build();
        return dtoMapper.toContactMessageResponse(contactMessageRepository.save(message));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ContactMessageResponse> getMessages(int page, int size) {
        return contactMessageRepository.findByArchivedFalse(descendingPageable(page, size))
                .map(dtoMapper::toContactMessageResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ContactMessageResponse getMessage(Long messageId) {
        return dtoMapper.toContactMessageResponse(getMessageOrThrow(messageId));
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        return contactMessageRepository.countByReadFalseAndArchivedFalse();
    }

    @Override
    @Transactional
    public ContactMessageResponse markRead(Long messageId, boolean read) {
        ContactMessage message = getMessageOrThrow(messageId);
        message.setRead(read);
        return dtoMapper.toContactMessageResponse(message);
    }

    @Override
    @Transactional
    public ContactMessageResponse reply(Long messageId, String replyText) {
        String clean = replyText == null ? "" : replyText.trim();
        if (clean.isEmpty()) {
            throw new BadRequestException("A reply is required.");
        }
        ContactMessage message = getMessageOrThrow(messageId);
        message.setReplyText(clean);
        message.setReplied(true);
        message.setRead(true);
        message.setRepliedAt(LocalDateTime.now());
        return dtoMapper.toContactMessageResponse(message);
    }

    @Override
    @Transactional
    public ContactMessageResponse archive(Long messageId) {
        ContactMessage message = getMessageOrThrow(messageId);
        message.setArchived(true);
        return dtoMapper.toContactMessageResponse(message);
    }

    @Override
    @Transactional
    public void deleteMessage(Long messageId) {
        contactMessageRepository.delete(getMessageOrThrow(messageId));
    }

    private ContactMessage getMessageOrThrow(Long messageId) {
        return contactMessageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("ContactMessage", "id", messageId));
    }

    private Pageable descendingPageable(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
