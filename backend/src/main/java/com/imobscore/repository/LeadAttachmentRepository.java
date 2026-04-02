package com.imobscore.repository;

import com.imobscore.entity.LeadAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadAttachmentRepository extends JpaRepository<LeadAttachment, Long> {
    List<LeadAttachment> findByLeadIdIn(List<Long> leadIds);
}
