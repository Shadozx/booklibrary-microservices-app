package com.shadoww.parserservice.util.parser.chapterlinks;

import com.shadoww.parserservice.util.parser.config.LoveReadConfig;
import com.shadoww.parserservice.util.parser.exepction.ParsingException;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.List;
import java.util.stream.IntStream;

public class LoveReadChapterLinks implements ChapterLinks {

    private final DocumentProvider documentProvider;

    public LoveReadChapterLinks() {
        this(new DefaultDocumentProvider());
    }

    public LoveReadChapterLinks(DocumentProvider documentProvider) {
        this.documentProvider = documentProvider;
    }

    @Override
    public List<String> getChapterLinks(String bookUrl, Document main) throws IOException {
        Element firstLinkElement = main.select("div.readBook > a").first();
        if (firstLinkElement == null) {
            throw new ParsingException("No chapter link found in main document");
        }
        String linkFirstPage = firstLinkElement.attr("href");

        Document firstPage = documentProvider.getDocument(linkFirstPage);
        if (firstPage == null) {
            throw new ParsingException("Failed to fetch first page for chapters");
        }
        int amount = firstPage.select(LoveReadConfig.CHAPTERS_LINKS_SELECTOR)
                .stream()
                .map(a -> Integer.parseInt(a.text()))
                .max(Integer::compareTo)
                .orElseThrow(() -> new ParsingException("Page is not valid to parse for chapters in Loveread chapter links!"));

        return IntStream.range(1, amount + 1)
                .mapToObj(n -> linkFirstPage.replaceAll("(p=)\\d+", "$1" + n))
                .toList();
    }
}