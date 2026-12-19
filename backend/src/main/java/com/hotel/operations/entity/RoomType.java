package com.hotel.operations.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "room_types", uniqueConstraints = @UniqueConstraint(name = "uk_room_type_name", columnNames = "type_name"))
public class RoomType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "type_name", nullable = false, length = 80) private String typeName;
    @Column(length = 500) private String description;
    @Column(name = "base_rate", nullable = false, precision = 12, scale = 2) private BigDecimal baseRate;
    @Column(name = "max_occupancy", nullable = false) private Integer maxOccupancy;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTypeName() { return typeName; } public void setTypeName(String typeName) { this.typeName = typeName; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public BigDecimal getBaseRate() { return baseRate; } public void setBaseRate(BigDecimal baseRate) { this.baseRate = baseRate; }
    public Integer getMaxOccupancy() { return maxOccupancy; } public void setMaxOccupancy(Integer maxOccupancy) { this.maxOccupancy = maxOccupancy; }
}
