package com.radarsocial.models;

import java.util.List;

public record NicheComparisonReport(
        String nicheCategory,
        int periodDays,
        String leaderHandle,
        List<NicheComparisonProfileItem> profiles,
        List<NicheThemeItem> marketThemes
) {
}
