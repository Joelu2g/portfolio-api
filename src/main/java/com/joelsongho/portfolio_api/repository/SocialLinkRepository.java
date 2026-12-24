package com.joelsongho.portfolio_api.repository;

import com.joelsongho.portfolio_api.entity.SocialLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SocialLinkRepository extends JpaRepository<SocialLink, Long> {

    List<SocialLink> findAllByOrderByDisplayOrderAsc();

    List<SocialLink> findByVisibleTrueOrderByDisplayOrderAsc();
}
