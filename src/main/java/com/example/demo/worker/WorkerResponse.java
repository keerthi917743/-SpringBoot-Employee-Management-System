package com.example.demo.worker;

import java.math.BigDecimal;

public class WorkerResponse {

    private final Long id;
    private final String name;
    private final String phone;
    private final Designation designation;
    private final BigDecimal dailyWageRate;
    private final Boolean active;

    public WorkerResponse(Long id,
                          String name,
                          String phone,
                          Designation designation,
                          BigDecimal dailyWageRate,
                          Boolean active) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.designation = designation;
        this.dailyWageRate = dailyWageRate;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public Designation getDesignation() {
        return designation;
    }

    public BigDecimal getDailyWageRate() {
        return dailyWageRate;
    }

    public Boolean getActive() {
        return active;
    }
}
