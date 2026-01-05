package com.opsplatform.backend.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "data_sources")
public class DataSource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(length = 20)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Lifecycle-Methoden für automatische Zeitstempel
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Constructors
    public DataSource() {
        // Default constructor
    }

    public DataSource(String name, String type, String status) {
        this.name = name;
        this.type = type;
        this.status = status;
    }

    // Getters and Setters
    public Long getId() { 
        return id;
    }

    public void setId(Long id) { 
        this.id = id;
    }

    public String getName() { 
        return name;
    }

    public void setName(String name) { 
        this.name = name;
    }

    public String getType() { 
        return type;
    }

    public void setType(String type) { 
        this.type = type;
    }

    public String getStatus() { 
        return status;
    }

    public void setStatus(String status) { 
        this.status = status;
    }

    public LocalDateTime getCreatedAt() { 
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() { 
        return updatedAt;
    }

    
    
}
