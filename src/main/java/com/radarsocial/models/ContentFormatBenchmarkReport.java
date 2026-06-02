package com.radarsocial.models;

import java.util.List;

public record ContentFormatBenchmarkReport(
        int periodDays,
        List<ContentFormatBenchmarkItem> formatItems,
        List<ProfileFormatBenchmarkItem> profileItems,
        List<OwnSocialAccount> ownAccounts
) {
}
