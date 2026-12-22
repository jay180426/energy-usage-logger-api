package io.github.jay180426.energylogger.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "readings")
public class Reading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal kwh;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    protected Reading() {
        // Required by JPA. Not for use in application code.
    }

    public Reading(Device device, BigDecimal kwh, Instant recordedAt) {
        this.device = device;
        this.kwh = kwh;
        this.recordedAt = recordedAt;
    }

    public Long getId() {
        return id;
    }

    public Device getDevice() {
        return device;
    }

    public BigDecimal getKwh() {
        return kwh;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}
