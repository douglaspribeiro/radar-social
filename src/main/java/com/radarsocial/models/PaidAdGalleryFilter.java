package com.radarsocial.models;

public record PaidAdGalleryFilter(
        String profileHandle,
        PaidAdSource source,
        PaidAdFormat format
) {
}
