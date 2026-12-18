package com.nameverify;

import jakarta.persistence.*;

@Entity
@Table(name = "members")
public class Member {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 200)
    private String fullName;
    private boolean active = true;

    protected Member() {}
    public Member(String fullName) { this.fullName = fullName.trim(); this.active = true; }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName.trim(); }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
