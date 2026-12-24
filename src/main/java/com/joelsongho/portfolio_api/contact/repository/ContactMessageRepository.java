package com.joelsongho.portfolio_api.contact.repository;

import com.joelsongho.portfolio_api.contact.entity.ContactMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {

    List<ContactMessage> findAllByOrderByCreatedAtDesc();

    List<ContactMessage> findByArchivedFalseOrderByCreatedAtDesc();

    List<ContactMessage> findByArchivedTrueOrderByCreatedAtDesc();

    List<ContactMessage> findByReadFalseAndArchivedFalseOrderByCreatedAtDesc();

    long countByReadFalseAndArchivedFalse();
}
