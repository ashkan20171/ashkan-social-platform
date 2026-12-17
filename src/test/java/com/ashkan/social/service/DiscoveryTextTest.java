package com.ashkan.social.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DiscoveryTextTest {
    @Test void extractsUniqueCaseInsensitiveHashtags() {
        assertEquals(2, DiscoveryText.hashtags("#Java #java #SpringBoot").size());
        assertTrue(DiscoveryText.containsHashtag("Learning #Java today", "#java"));
    }

    @Test void supportsPersianHashtagsAndRejectsEmbeddedHash() {
        assertTrue(DiscoveryText.containsHashtag("امروز #برنامه_نویسی عالی بود", "برنامه_نویسی"));
        assertFalse(DiscoveryText.containsHashtag("abc#tag", "tag"));
        assertTrue(DiscoveryText.hashtags(null).isEmpty());
    }
}
