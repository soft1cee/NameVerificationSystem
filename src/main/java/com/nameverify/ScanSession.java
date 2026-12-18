package com.nameverify;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "scan_sessions")
public class ScanSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime scanDate;
    private String imageName;
    private int totalMembers;
    private int totalFound;
    private int totalMissing;
    private int totalReview;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ScanResult> results = new ArrayList<>();

    protected ScanSession() {}
    public ScanSession(String imageName) {
        this.scanDate = LocalDateTime.now();
        this.imageName = imageName == null ? "" : imageName;
    }
    public void addResult(ScanResult result) { results.add(result); result.setSession(this); }
    public Long getId() { return id; }
    public LocalDateTime getScanDate() { return scanDate; }
    public String getImageName() { return imageName; }
    public int getTotalMembers() { return totalMembers; }
    public void setTotalMembers(int v) { totalMembers = v; }
    public int getTotalFound() { return totalFound; }
    public void setTotalFound(int v) { totalFound = v; }
    public int getTotalMissing() { return totalMissing; }
    public void setTotalMissing(int v) { totalMissing = v; }
    public int getTotalReview() { return totalReview; }
    public void setTotalReview(int v) { totalReview = v; }
    public List<ScanResult> getResults() { return results; }
}
