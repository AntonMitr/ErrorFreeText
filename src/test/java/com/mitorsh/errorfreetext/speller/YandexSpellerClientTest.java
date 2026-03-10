package com.mitorsh.errorfreetext.speller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class YandexSpellerClientTest {

    @Test
    void shouldDetectDigitsAndUrls() {
        String inputText = "Text 123 and https://example.com";
        int options = YandexSpellerClient.buildOptions(inputText);
        int expectedOptions = 2 + 4;
        assertThat(options).isEqualTo(expectedOptions);
    }

    @Test
    void shouldProduceChunksWithinLimit() {
        String longText = "a".repeat(25000);
        List<String> chunks = YandexSpellerClient.splitText(longText, 10000);
        int maxChunkSize = 10000;
        assertThat(chunks).hasSize(3);
        assertThat(chunks.get(0)).hasSizeLessThanOrEqualTo(maxChunkSize);
        assertThat(chunks.get(1)).hasSizeLessThanOrEqualTo(maxChunkSize);
        assertThat(chunks.get(2)).hasSizeLessThanOrEqualTo(maxChunkSize);
    }

    @Test
    void shouldReplaceErrorInText() {
        String originalText = "Ths is bad text";
        SpellResult wrongWordError = new SpellResult(
                1,
                0,
                0,
                0,
                3,
                "Ths",
                List.of("This")
        );
        String correctedText = YandexSpellerClient.applyCorrections(originalText, List.of(wrongWordError));
        assertThat(correctedText).isEqualTo("This is bad text");
    }
}

