package com.foreverbloom.repository;

import com.foreverbloom.entity.ContactMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {

    Page<ContactMessage> findByArchivedFalse(Pageable pageable);

    long countByReadFalseAndArchivedFalse();

    long countByArchivedFalse();
}
