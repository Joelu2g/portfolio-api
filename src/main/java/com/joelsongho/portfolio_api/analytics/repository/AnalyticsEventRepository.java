package com.joelsongho.portfolio_api.analytics.repository;

import com.joelsongho.portfolio_api.analytics.entity.AnalyticsEvent;
import com.joelsongho.portfolio_api.analytics.enums.AnalyticsEventType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AnalyticsEventRepository extends JpaRepository<AnalyticsEvent, Long> {

    long countByEventType(AnalyticsEventType eventType);

    long countByEventTypeAndCreatedAtAfter(AnalyticsEventType eventType, LocalDateTime after);

    long countByEventTypeAndProjectId(AnalyticsEventType eventType, Long projectId);

    List<AnalyticsEvent> findByEventTypeOrderByCreatedAtDesc(AnalyticsEventType eventType);
}
