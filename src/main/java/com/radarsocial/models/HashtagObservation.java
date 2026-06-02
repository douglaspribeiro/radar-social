package com.radarsocial.models;

import java.time.LocalDate;

public record HashtagObservation(
        long id,
        long profileId,
        long publicationId,
        SocialNetwork network,
        String hashtag,
        LocalDate observedDate,
        int occurrences
) {
}
