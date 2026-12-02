package com.kessler8.audit;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "cognitive_audit_logs")
public class AuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String prompt;

    @Column(nullable = false)
    private String activatedSpecialists;

    @Column(nullable = false)
    private double routingConfidence;

    @Column(nullable = false)
    private boolean actionApproved;

    @Column(nullable = false)
    private String guardRuleCode;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public AuditLogEntity() {}

    public AuditLogEntity(String prompt, String activatedSpecialists, double routingConfidence, boolean actionApproved, String guardRuleCode) {
        this.prompt = prompt;
        this.activatedSpecialists = activatedSpecialists;
        this.routingConfidence = routingConfidence;
        this.actionApproved = actionApproved;
        this.guardRuleCode = guardRuleCode;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getPrompt() { return prompt; }
    public String getActivatedSpecialists() { return activatedSpecialists; }
    public double getRoutingConfidence() { return routingConfidence; }
    public boolean isActionApproved() { return actionApproved; }
    public String getGuardRuleCode() { return guardRuleCode; }
    public Instant getCreatedAt() { return createdAt; }
}
