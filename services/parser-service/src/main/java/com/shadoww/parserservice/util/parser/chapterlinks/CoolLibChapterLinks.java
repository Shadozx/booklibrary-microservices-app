package com.shadoww.parserservice.util.parser.chapterlinks;

import org.jsoup.nodes.Document;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CoolLibChapterLinks implements ChapterLinks {
    @Override
    public List<String> getChapterLinks(String bookUrl, Document main) {
        return List.of(bookUrl + "/read");
    }
}
