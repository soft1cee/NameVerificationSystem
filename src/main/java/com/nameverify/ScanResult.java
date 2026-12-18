package com.nameverify;

import jakarta.persistence.*;

@Entity
@Table(name = "scan_results")
public class ScanResult {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ScanSession session;
    private Long memberId;
    @Column(length = 200)
    private String expectedName;
    @Column(length = 200)
    private String detectedName;
    private String status;
    private double confidence;

    protected ScanResult() {}
    public ScanResult(Long memberId, String expectedName, String detectedName, String status, double confidence) {
        this.memberId = memberId; this.expectedName = expectedName;
        this.detectedName = detectedName; this.status = status; this.confidence = confidence;
    }
    void setSession(ScanSession session) { this.session = session; }
    public Long getId() { return id; }
    public Long getMemberId() { return memberId; }
    public String getExpectedName() { return expectedName; }
    public String getDetectedName() { return detectedName; }
    public String getStatus() { return status; }
    public double getConfidence() { return confidence; }
}
