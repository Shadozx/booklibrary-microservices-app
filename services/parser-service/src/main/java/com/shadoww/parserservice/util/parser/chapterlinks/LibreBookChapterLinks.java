package com.shadoww.parserservice.util.parser.chapterlinks;

import com.shadoww.parserservice.util.parser.config.LibreBookConfig;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.util.List;

public class LibreBookChapterLinks implements ChapterLinks {
    @Override
    public List<String> getChapterLinks(String bookUrl, Document main) {
        return main.select(LibreBookConfig.CHAPTER_LINKS_SELECTOR)
                .stream()
                .filter(e -> e.hasAttr("href"))
                .map(e -> e.attr("href"))
                .toList();
    }
}