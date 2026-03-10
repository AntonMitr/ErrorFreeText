package com.mitorsh.errorfreetext.speller;

import java.util.List;

public record YandexSpellerError(
        int code,
        int pos,
        int row,
        int col,
        int len,
        String word,
        List<String> s
) {
}

