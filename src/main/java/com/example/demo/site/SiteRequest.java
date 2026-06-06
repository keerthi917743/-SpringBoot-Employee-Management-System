package com.example.demo.site;

import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Setter
public class SiteRequest {

    @NotBlank
    private String siteName;

    @NotBlank
    private String location;

    private Boolean active;

    public String getSiteName() {
        return siteName;
    }

    public String getLocation() {
        return location;
    }

    public Boolean getActive() {
        return active;
    }
}
