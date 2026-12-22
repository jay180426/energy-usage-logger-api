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

    /** Daily report: total kWh per device in [start, end), sorted by device name. */
    @Query(value = """
            SELECT d.id        AS "deviceId",
                   d.name      AS "deviceName",
                   d.type      AS "deviceType",
                   SUM(r.kwh)  AS "totalKwh",
                   COUNT(*)    AS "readingCount"
            FROM readings r
            JOIN devices d ON d.id = r.device_id
            WHERE r.recorded_at >= :start
              AND r.recorded_at <  :end
            GROUP BY d.id, d.name, d.type
            ORDER BY d.name
            """, nativeQuery = true)
    List<DeviceUsageRow> totalsPerDevice(Instant start, Instant end);

    /** Top report: total kWh per device in [start, end), highest first, name as tie-breaker. */
    @Query(value = """
            SELECT d.id        AS "deviceId",
                   d.name      AS "deviceName",
                   d.type      AS "deviceType",
                   SUM(r.kwh)  AS "totalKwh",
                   COUNT(*)    AS "readingCount"
            FROM readings r
            JOIN devices d ON d.id = r.device_id
            WHERE r.recorded_at >= :start
              AND r.recorded_at <  :end
            GROUP BY d.id, d.name, d.type
            ORDER BY "totalKwh" DESC, d.name
            """, nativeQuery = true)
    List<DeviceUsageRow> topDevices(Instant start, Instant end);
}
