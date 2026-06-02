package com.radarsocial.models;

import java.util.List;

public record PublicPanelSnapshot(
        PublicShareLink link,
        List<SocialPublication> publications,
        List<PublicationAlert> alerts
) {
}
