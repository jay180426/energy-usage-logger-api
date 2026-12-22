package io.github.jay180426.energylogger.repository;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.jay180426.energylogger.TestcontainersConfiguration;
import io.github.jay180426.energylogger.model.Device;
import io.github.jay180426.energylogger.model.Reading;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class ReadingRepositoryReportTest {

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private ReadingRepository readingRepository;

    @Test
    void totalsPerDeviceSumsOnlyReadingsInsideTheDayAndSortsByName() {
        Device alpha = deviceRepository.save(new Device("alpha", "server"));
        Device beta = deviceRepository.save(new Device("beta", "laptop"));
        readingRepository.saveAll(List.of(
                new Reading(beta, kwh("0.750"), at("2026-01-10T12:00:00Z")),
                new Reading(alpha, kwh("1.000"), at("2026-01-10T00:00:00Z")),  // first instant of the day: included
                new Reading(alpha, kwh("2.500"), at("2026-01-10T23:59:59Z")),  // last second of the day: included
                new Reading(alpha, kwh("9.000"), at("2026-01-11T00:00:00Z")),  // next day: excluded
                new Reading(beta, kwh("5.000"), at("2026-01-09T23:59:59Z")))); // previous day: excluded
        readingRepository.flush();

        List<DeviceUsageRow> rows = readingRepository.totalsPerDevice(
                at("2026-01-10T00:00:00Z"), at("2026-01-11T00:00:00Z"));

        assertThat(rows).extracting(DeviceUsageRow::getDeviceName).containsExactly("alpha", "beta");
        assertThat(rows.get(0).getTotalKwh()).isEqualByComparingTo("3.500");
        assertThat(rows.get(0).getReadingCount()).isEqualTo(2L);
        assertThat(rows.get(1).getTotalKwh()).isEqualByComparingTo("0.750");
        assertThat(rows.get(1).getReadingCount()).isEqualTo(1L);
    }

    @Test
    void topDevicesRanksByTotalDescendingWithNameAsTieBreaker() {
        Device alpha = deviceRepository.save(new Device("alpha", "server"));
        Device beta = deviceRepository.save(new Device("beta", "laptop"));
        Device gamma = deviceRepository.save(new Device("gamma", "router"));
        readingRepository.saveAll(List.of(
                new Reading(alpha, kwh("1.000"), at("2026-01-05T10:00:00Z")),
                new Reading(alpha, kwh("100.000"), at("2025-12-01T10:00:00Z")), // outside the window: excluded
                new Reading(gamma, kwh("5.000"), at("2026-01-06T10:00:00Z")),
                new Reading(beta, kwh("2.000"), at("2026-01-07T10:00:00Z")),
                new Reading(beta, kwh("3.000"), at("2026-01-08T10:00:00Z"))));  // beta total 5.000 = tie with gamma
        readingRepository.flush();

        List<DeviceUsageRow> rows = readingRepository.topDevices(
                at("2026-01-04T00:00:00Z"), at("2026-01-11T00:00:00Z"));

        assertThat(rows).extracting(DeviceUsageRow::getDeviceName).containsExactly("beta", "gamma", "alpha");
        assertThat(rows.get(0).getTotalKwh()).isEqualByComparingTo("5.000");
        assertThat(rows.get(0).getReadingCount()).isEqualTo(2L);
        assertThat(rows.get(2).getTotalKwh()).isEqualByComparingTo("1.000");
    }

    private static Instant at(String isoInstant) {
        return Instant.parse(isoInstant);
    }

    private static BigDecimal kwh(String value) {
        return new BigDecimal(value);
    }
}
