package com.example.demo.site;

import com.example.demo.exception.NotFoundApiException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class SiteService {

    private final SiteRepository siteRepository;

    public List<SiteResponse> getSites() {
        return siteRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public SiteResponse createSite(SiteRequest request) {
        Site site = new Site(
                request.getSiteName(),
                request.getLocation(),
                request.getActive() == null || request.getActive()
        );

        return toResponse(siteRepository.save(site));
    }

    public SiteResponse updateSite(Long siteId, SiteRequest request) {
        Site site = siteRepository.findById(siteId)
                .orElseThrow(() -> new NotFoundApiException(
                        "SITE_NOT_FOUND",
                        "Site with id " + siteId + " does not exist"
                ));

        site.setSiteName(request.getSiteName());
        site.setLocation(request.getLocation());
        if (request.getActive() != null) {
            site.setActive(request.getActive());
        }

        return toResponse(siteRepository.save(site));
    }

    private SiteResponse toResponse(Site site) {
        return new SiteResponse(
                site.getId(),
                site.getSiteName(),
                site.getLocation(),
                site.getActive()
        );
    }
}
