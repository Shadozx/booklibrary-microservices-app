package com.shadoww.parserservice.util.parser.chapterlinks;

import org.jsoup.nodes.Document;

import java.io.IOException;
import java.util.List;

public class FlibustaChapterLinks implements ChapterLinks{
    @Override
    public List<String> getChapterLinks(String bookUrl, Document main) throws IOException {
        return List.of(bookUrl + "/read");
    }
}
