package com.shadoww.parserservice.util.parser.builders;

import com.shadoww.parserservice.util.parser.chapterlinks.ChapterLinks;
import com.shadoww.parserservice.util.parser.elementsformatter.ElementsFormatter;
import com.shadoww.parserservice.util.parser.interfaces.*;
import com.shadoww.parserservice.util.parser.parsers.ChapterParser;
import com.shadoww.parserservice.util.parser.processor.ChapterPageProcessor;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import com.shadoww.parserservice.util.parser.selectors.ChapterSelectors;
import lombok.Getter;

import java.util.List;
import java.util.Objects;

@Getter
public class ChapterParserBuilder {

    private final ParserBuilder parserBuilder;

    private final ChapterParser chapterParser;

    private final ChapterPageProcessor processor;

    private final ChapterSelectors chapterSelectors;

    private DocumentProvider documentProvider;

    public ChapterParserBuilder(ParserBuilder parserBuilder) {
        this.parserBuilder = parserBuilder;

        processor = new ChapterPageProcessor();

        this.chapterParser = new ChapterParser(processor);
        this.chapterSelectors = new ChapterSelectors();
        processor.setChapterSelectors(chapterSelectors);

    }


    public ChapterParserBuilder links(ChapterLinks chapterLinks) {
        Objects.requireNonNull(chapterLinks, "Chapter Links processor must not be null!");

//        System.out.println(chapterLinks);
        this.chapterSelectors.setChapterLinks(chapterLinks);

//        System.out.println(chapterSelectors);
        return this;
    }

    public ChapterParserBuilder filterElements(FilterElements filterElements) {
        Objects.requireNonNull(filterElements, "Filter elements processor must not be null!");

        this.chapterSelectors.setFilterElements(filterElements);

        return this;
    }

    public ChapterParserBuilder switcher(ChapterSelectorSwitcher switcher) {
        Objects.requireNonNull(switcher, "Chapter switcher must not be null!");

        this.chapterSelectors.setSwitcher(switcher);

        return this;
    }

    public ChapterParserBuilder format(ElementsFormatter elementsFormatter) {
        Objects.requireNonNull(elementsFormatter, "Elements formatter must not be null!");

        this.chapterSelectors.setElementsFormatter(elementsFormatter);

        return this;
    }


    public ChapterParserBuilder excludedElements(List<String> elements) {
        this.chapterSelectors.setExcludedElements(elements);

        return this;
    }

    public ChapterParserBuilder unwrapElements(List<String> elements) {
        if (Objects.isNull(elements) || elements.isEmpty()) {
            throw new IllegalArgumentException("HTML tags to unwrap cannot be null or empty");
        }

        this.chapterSelectors.setElementsToUnwrap(elements);

        return this;
    }

    public ChapterParserBuilder withDocumentProvider(DocumentProvider provider) {
        Objects.requireNonNull(provider, "Document provider must be not null!");

        this.documentProvider = provider;
        this.processor.setDocumentProvider(provider);

        return this;
    }


    public ChapterSelectorBuilder chapter() {
        return new ChapterSelectorBuilder(this);
    }


    public ParserBuilder and() {
        this.chapterParser.setChapterSelectors(this.chapterSelectors);
        this.chapterParser.setDocumentProvider(this.documentProvider);
        return this.parserBuilder;
    }
}
