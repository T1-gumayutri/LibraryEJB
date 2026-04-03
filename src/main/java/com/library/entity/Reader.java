package com.library.entity;

import jakarta.persistence.*;

@Entity
public class Reader {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long readerId;
    private String name;
    private String email;
    private String phone;

    // Getters and Setters
    public Long getReaderId() { return readerId; }
    public void setReaderId(Long readerId) { this.readerId = readerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}