package com.example.demo.worker;

import lombok.Setter;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Setter
public class WorkerRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String phone;

    @NotNull
    private Designation designation;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal dailyWageRate;

    private Boolean active;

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
