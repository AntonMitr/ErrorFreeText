package com.mitorsh.errorfreetext.speller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class YandexSpellerClientTest {

    @Test
    void buildOptionsDetectsDigitsAndUrls() {
        String text = "Text 123 and https://example.com";
        int options = YandexSpellerClient.buildOptions(text);
        assertThat(options).isEqualTo(2 + 4);
    }

    @Test
    void splitTextProducesChunksWithinLimit() {
        String text = "a".repeat(25000);
        var chunks = YandexSpellerClient.splitText(text, 10000);
        assertThat(chunks).hasSize(3);
        assertThat(chunks.get(0)).hasSizeLessThanOrEqualTo(10000);
        assertThat(chunks.get(1)).hasSizeLessThanOrEqualTo(10000);
        assertThat(chunks.get(2)).hasSizeLessThanOrEqualTo(10000);
    }

    @Test
    void applyCorrectionsReplacesSubstrings() {
        String original = "Ths is bad text";
        var error = new YandexSpellerError(
                1,
                0,
                0,
                0,
                3,
                "Ths",
                List.of("This")
        );
        String corrected = YandexSpellerClient.applyCorrections(original, List.of(error));
        assertThat(corrected).isEqualTo("This is bad text");
    }
}

