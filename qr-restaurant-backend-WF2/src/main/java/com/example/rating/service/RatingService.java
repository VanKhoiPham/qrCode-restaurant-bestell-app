package com.example.rating.service;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RatingService {

    // TODO: @Transactional public Rating saveInternal(...)

    public String buildGoogleReviewLinkByPlaceId(String placeId) {
        return "https://search.google.com/local/writereview?placeid=" + placeId;
    }

    public String buildGoogleReviewLinkByQuery(String query) {
        // example query: "Restaurant ABC, Da Nang"
        return "https://www.google.com/search?q=" + java.net.URLEncoder.encode(query, java.nio.charset.StandardCharsets.UTF_8)
                + "&ludocid=0#lrd=0x:0x,1,,,";
    }
}
