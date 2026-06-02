package com.radarsocial.models;

import java.util.List;

public record InfluencerPartnerReport(
        String competitorHandle,
        int periodDays,
        List<InfluencerPartnerReportItem> items,
        List<InfluencerNetworkNode> nodes,
        List<InfluencerNetworkEdge> edges
) {
}
