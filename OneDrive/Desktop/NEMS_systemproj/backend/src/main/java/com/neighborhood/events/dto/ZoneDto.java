package com.neighborhood.events.dto;

public class ZoneDto {
    private Long id;
    private String zoneName;
    private String description;
    private String boundaries;
    private Long coordinatorId;
    private String coordinatorName;
    private Integer population;

    public ZoneDto() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBoundaries() { return boundaries; }
    public void setBoundaries(String boundaries) { this.boundaries = boundaries; }

    public Long getCoordinatorId() { return coordinatorId; }
    public void setCoordinatorId(Long coordinatorId) { this.coordinatorId = coordinatorId; }

    public String getCoordinatorName() { return coordinatorName; }
    public void setCoordinatorName(String coordinatorName) { this.coordinatorName = coordinatorName; }

    public Integer getPopulation() { return population; }
    public void setPopulation(Integer population) { this.population = population; }
}