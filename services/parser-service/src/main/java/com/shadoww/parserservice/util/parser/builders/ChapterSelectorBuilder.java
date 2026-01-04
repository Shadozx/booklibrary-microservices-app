package com.shadoww.parserservice.util.parser.builders;


import com.shadoww.parserservice.util.parser.chapterlinks.ChapterLinks;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.textconvector.TextConvector;
import com.shadoww.parserservice.util.parser.selectors.ChapterSelector;

public class ChapterSelectorBuilder {

    private final ChapterParserBuilder chapterParserBuilder;

    private final ChapterSelector chapterSelector;


    public ChapterSelectorBuilder(ChapterParserBuilder chapterParserBuilder) {
        this.chapterSelector = new ChapterSelector();

        this.chapterParserBuilder = chapterParserBuilder;
    }

    public ChapterSelectorBuilder links(ChapterLinks chapterLinks) {

        this.chapterSelector.setChapterLinks(chapterLinks);


        return this;
    }

    public ChapterSelectorBuilder title(String... titles) {

        chapterSelector.addTitles(titles);


        return this;
    }

    public ChapterSelectorBuilder text(String text) {

        chapterSelector.setTextSelector(text);


        return this;
    }

    public ChapterSelectorBuilder textConvector(TextConvector textConvector) {

        this.chapterSelector.setTextConvector(textConvector);

        return this;
    }


    public ChapterSelectorBuilder paragraph(ParagraphProcessor paragraphProcessor) {
        this.chapterSelector.setParagraphProcessor(paragraphProcessor);

        return this;
    }

    public ChapterSelectorBuilder selector(String selector) {
        chapterSelector.setSelector(selector);

        return this;
    }


    public ChapterParserBuilder back() {

        this.chapterParserBuilder.getChapterSelectors().addSelectors(this.chapterSelector);

        return this.chapterParserBuilder;
    }
}
