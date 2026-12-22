package io.github.jay180426.energylogger.repository;

import io.github.jay180426.energylogger.model.Reading;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ReadingRepository extends JpaRepository<Reading, Long> {

    @Query("""
            select r from Reading r
            where r.device.id = :deviceId
              and r.recordedAt >= :from
              and r.recordedAt < :to
            order by r.recordedAt
            """)
    List<Reading> findForDeviceBetween(Long deviceId, Instant from, Instant to);
}
