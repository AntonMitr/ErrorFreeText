package com.mitorsh.errorfreetext.speller;

import com.mitorsh.errorfreetext.model.TaskLanguage;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class YandexSpellerClient {

    private static final Logger log = LoggerFactory.getLogger(YandexSpellerClient.class);

    private static final int MAX_TEXT_LENGTH = 10_000;
    private static final int OPTION_IGNORE_DIGITS = 2;
    private static final int OPTION_IGNORE_URLS = 4;
    private static final Pattern URL_PATTERN = Pattern.compile("(?i)(https?://\\S+|www\\.\\S+)");

    private final WebClient webClient;
    private final Duration timeout;

    public YandexSpellerClient(
            @Value("${app.speller.base-url}") String baseUrl,
            @Value("${app.speller.timeout:5s}") Duration timeout,
            WebClient.Builder builder
    ) {
        this.webClient = builder
                .baseUrl(baseUrl)
                .build();
        this.timeout = timeout;
    }

    public String correctText(String text, TaskLanguage language) {
        List<String> textChunks = splitText(text, MAX_TEXT_LENGTH);
        int options = buildOptions(text);

        StringBuilder correctedText = new StringBuilder(text.length());
        for (String chunk : textChunks) {
            List<SpellResult> errors = callSpeller(chunk, language, options);
            correctedText.append(applyCorrections(chunk, errors));
        }
        return correctedText.toString();
    }

    private List<SpellResult> callSpeller(String text, TaskLanguage language, int options) {
        try {
            SpellResult[] result = webClient.post()
                    .uri("/checkText")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData("text", text)
                            .with("lang", language.toYandexLang())
                            .with("options", String.valueOf(options)))
                    .retrieve()
                    .bodyToMono(SpellResult[].class)
                    .timeout(timeout)
                    .block();

            if (result == null || result.length == 0) {
                return List.of();
            }
            return Arrays.asList(result);
        } catch (Exception ex) {
            log.error("Error calling Yandex Speller", ex);
            throw ex;
        }
    }

    static List<String> splitText(String text, int maxChunkSize) {
        List<String> result = new ArrayList<String>();
        int length = text.length();
        int offset = 0;
        while (offset < length) {
            int end = Math.min(offset + maxChunkSize, length);
            if (end < length) {
                int lastSpace = text.lastIndexOf(' ', end);
                if (lastSpace > offset + maxChunkSize / 2) {
                    end = lastSpace + 1;
                }
            }
            result.add(text.substring(offset, end));
            offset = end;
        }
        return result;
    }

    static String applyCorrections(String original, List<SpellResult> errors) {
        if (errors == null || errors.isEmpty()) {
            return original;
        }
        StringBuilder builder = new StringBuilder(original);
        List<SpellResult> sorted = new ArrayList<>(errors);
        sorted.sort(Comparator.comparingInt(SpellResult::pos).reversed());
        for (SpellResult error : sorted) {
            if (error.s() == null || error.s().isEmpty()) {
                continue;
            }
            int start = error.pos();
            int end = Math.min(start + error.len(), builder.length());
            if (start < 0 || start >= builder.length()) {
                continue;
            }
            builder.replace(start, end, error.s().get(0));
        }
        return builder.toString();
    }

    static int buildOptions(String text) {
        int options = 0;
        if (text.chars().anyMatch(Character::isDigit)) {
            options |= OPTION_IGNORE_DIGITS;
        }
        if (URL_PATTERN.matcher(text).find()) {
            options |= OPTION_IGNORE_URLS;
        }
        return options;
    }
}

