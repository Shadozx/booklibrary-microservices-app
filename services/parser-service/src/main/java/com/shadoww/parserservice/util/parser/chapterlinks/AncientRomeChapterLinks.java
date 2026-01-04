package com.shadoww.parserservice.util.parser.chapterlinks;

import com.shadoww.parserservice.util.parser.config.AncientRomeConfig;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.util.List;

public class AncientRomeChapterLinks implements ChapterLinks {
    @Override
    public List<String> getChapterLinks(String bookUrl, Document main) throws IOException {
        main.select("a[rel], #idr").remove();

        return main.select(AncientRomeConfig.CHAPTERS_LINKS_SELECTOR)
                .stream()
                .map(el -> el.absUrl("href"))
                .distinct()
                .toList();
    }
}
