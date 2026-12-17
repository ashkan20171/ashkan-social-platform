package com.ashkan.social.service;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Text helpers shared by discovery search and trend aggregation. */
public final class DiscoveryText {
    private static final Pattern HASHTAG = Pattern.compile("(?iu)(?<![\\p{L}\\p{N}_])#([\\p{L}\\p{N}_]{2,40})");

    private DiscoveryText() { }

    public static Set<String> hashtags(String content) {
        if (content == null || content.isBlank()) return Set.of();
        Matcher matcher = HASHTAG.matcher(content);
        Set<String> tags = new HashSet<>();
        while (matcher.find()) tags.add(matcher.group(1).toLowerCase(Locale.ROOT));
        return Set.copyOf(tags);
    }

    public static boolean containsHashtag(String content, String tag) {
        if (tag == null || tag.isBlank()) return false;
        return hashtags(content).contains(tag.replaceFirst("^#", "").toLowerCase(Locale.ROOT));
    }
}
