package com.shadoww.parserservice.util.parser.factories;

import com.shadoww.parserservice.util.parser.chapterlinks.ChapterLinks;
import com.shadoww.parserservice.util.parser.chapterlinks.FlibustaChapterLinks;
import com.shadoww.parserservice.util.parser.config.FlibustaConfig;
import com.shadoww.parserservice.util.parser.paragraphprocessor.FlibustaParagraphProcessor;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import com.shadoww.parserservice.util.parser.textconvector.DefaultTextConvector;
import com.shadoww.parserservice.util.parser.textconvector.TextConvector;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.parsers.Parser;

/**
 * Factory class for creating a parser for the Flibusta website (flibusta.site).
 */
public class FlibustaSiteParserFactory extends AbstractParserFactory {

    private final DocumentProvider documentProvider;
    private final ParagraphProcessor paragraphProcessor;
    private final TextConvector textConvector;

    private final ChapterLinks chapterLinks;

    public FlibustaSiteParserFactory() {
        this(new DefaultDocumentProvider());
    }

    public FlibustaSiteParserFactory(DocumentProvider documentProvider) {
        this(documentProvider, new FlibustaParagraphProcessor(), new DefaultTextConvector(), new FlibustaChapterLinks());
    }

    public FlibustaSiteParserFactory(DocumentProvider documentProvider, ParagraphProcessor paragraphProcessor, TextConvector textConvector, ChapterLinks chapterLinks) {
        super(FlibustaConfig.HOST);
        this.documentProvider = documentProvider;
        this.paragraphProcessor = paragraphProcessor;
        this.textConvector = textConvector;
        this.chapterLinks = chapterLinks;
    }


    @Override
    public Parser createParser() {
        return createBaseParserBuilder()
                .books()
                .withDocumentProvider(documentProvider)
                .authorBooks()
                .urlPatterns(FlibustaConfig.AUTHOR_BOOKS_MATCHER)
                .excludedElements(FlibustaConfig.AUTHOR_BOOKS_DELETE_ELEMENTS)
                .selector(FlibustaConfig.AUTHOR_BOOKS_SELECTOR)
                .back()
                .seriesBooks()
                .urlPatterns(FlibustaConfig.SERIES_BOOKS_MATCHER)
                .selector(FlibustaConfig.SERIES_BOOKS_SELECTOR)
                .excludedElements(FlibustaConfig.SERIES_BOOKS_DELETE_ELEMENTS)
                .back()
                .and()

                .author()
                .withDocumentProvider(documentProvider)
                .urlPatterns(FlibustaConfig.AUTHOR_MATCHERS)
                .name(FlibustaConfig.AUTHOR_NAME_SELECTOR)
                .biography(FlibustaConfig.AUTHOR_BIOGRAPHY_SELECTOR)
                .excludedElements(FlibustaConfig.AUTHOR_EXCLUDED_ELEMENTS)
                .and()

                .series()
                .withDocumentProvider(documentProvider)
                .urlPatterns(FlibustaConfig.SERIES_MATCHER)
                .name(FlibustaConfig.SERIES_NAME_SELECTOR)
                .and()

                .bookImage()
                .withDocumentProvider(documentProvider)
                .image(FlibustaConfig.BOOK_IMAGE_SELECTOR)
                .and()

                .book()
                .withDocumentProvider(documentProvider)
                .urlPatters(FlibustaConfig.BOOK_MATCHERS)
                .title(FlibustaConfig.BOOK_TITLE_SELECTOR)
                .description(FlibustaConfig.BOOK_DESCRIPTION_SELECTOR)
                .and()

                .chapters()
                .withDocumentProvider(documentProvider)
                .links(chapterLinks)
                .filterElements(i -> !(i.tagName().equals("p") && i.parent().hasClass("book")))
                .excludedElements(FlibustaConfig.CHAPTERS_DELETE_ELEMENTS)

                .chapter()
                .paragraph(paragraphProcessor)
                .selector(FlibustaConfig.CHAPTER_SELECTOR)
                .text(FlibustaConfig.CHAPTER_TEXT_SELECTOR)
                .title(FlibustaConfig.CHAPTER_TITLE_SELECTOR)
                .textConvector(textConvector)
                .back()
                .and()
                .build();
    }
}