package com.example.demo.site;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping(path = "api/sites")
@AllArgsConstructor
public class SiteController {

    private final SiteService siteService;

    @GetMapping
    public List<SiteResponse> getSites() {
        return siteService.getSites();
    }

    @PostMapping
    public SiteResponse createSite(@Valid @RequestBody SiteRequest request) {
        return siteService.createSite(request);
    }

    @PutMapping(path = "{siteId}")
    public SiteResponse updateSite(
            @PathVariable("siteId") Long siteId,
            @Valid @RequestBody SiteRequest request) {
        return siteService.updateSite(siteId, request);
    }
}
