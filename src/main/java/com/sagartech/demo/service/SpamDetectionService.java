package com.sagartech.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SpamDetectionService {

    private static final Pattern URL_PATTERN = Pattern.compile(
        "\\b(https?://|www\\.)[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]"
    );

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"
    );

    private static final List<String> SPAM_KEYWORDS = Arrays.asList(
        "buy now", "click here", "limited offer", "act now", "free money"
    );

    /**
     * Simple spam detection heuristics
     * Returns true if content appears to be spam
     */
    public boolean detectSpam(String content) {
        String lowerContent = content.toLowerCase();

        // Check for URLs
        if (URL_PATTERN.matcher(content).find()) {
            log.warn("Potential spam detected: contains URL");
            return true;
        }

        // Check for email addresses
        if (EMAIL_PATTERN.matcher(content).find()) {
            log.warn("Potential spam detected: contains email");
            return true;
        }

        // Check for spam keywords
        for (String keyword : SPAM_KEYWORDS) {
            if (lowerContent.contains(keyword)) {
                log.warn("Potential spam detected: contains keyword '{}'", keyword);
                return true;
            }
        }

        // Check for excessive repetition
        if (hasExcessiveRepetition(content)) {
            log.warn("Potential spam detected: excessive repetition");
            return true;
        }

        // Check for excessive caps
        long capsCount = content.chars().filter(Character::isUpperCase).count();
        double capsRatio = (double) capsCount / content.length();
        if (capsRatio > 0.5 && content.length() > 50) {
            log.warn("Potential spam detected: excessive capitals");
            return true;
        }

        return false;
    }

    private boolean hasExcessiveRepetition(String content) {
        String[] words = content.split("\\s+");
        if (words.length < 5) return false;

        Map<String, Long> wordCounts = Arrays.stream(words)
            .collect(Collectors.groupingBy(w -> w.toLowerCase(), Collectors.counting()));

        long maxCount = wordCounts.values().stream().max(Long::compare).orElse(0L);
        return maxCount > words.length * 0.3;
    }
}
