package com.example.demo.site;

public class SiteResponse {

    private final Long id;
    private final String siteName;
    private final String location;
    private final Boolean active;

    public SiteResponse(Long id, String siteName, String location, Boolean active) {
        this.id = id;
        this.siteName = siteName;
        this.location = location;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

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
