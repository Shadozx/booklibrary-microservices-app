package com.shadoww.parserservice.util.parser.factories;

import com.shadoww.parserservice.util.parser.chapterlinks.ChapterLinks;
import com.shadoww.parserservice.util.parser.chapterlinks.CoolLibChapterLinks;
import com.shadoww.parserservice.util.parser.config.CoolLibConfig;
import com.shadoww.parserservice.util.parser.elementsformatter.CoollibElementsFormatter;
import com.shadoww.parserservice.util.parser.elementsformatter.ElementsFormatter;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.textconvector.TextConvector;
import com.shadoww.parserservice.util.parser.paragraphprocessor.CoolLibParagraphProcessor;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.parsers.Parser;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import com.shadoww.parserservice.util.parser.textconvector.DefaultTextConvector;

/**
 * Factory class for creating a parser for the CoolLib website (coollib.net, coollib.in, coollib.xyz).
 */
public class CoolLibParserFactory extends AbstractParserFactory {

    private final DocumentProvider documentProvider;
    private final ParagraphProcessor paragraphProcessor;
    private final TextConvector textConvector;

    private final ElementsFormatter elementsFormatter;

    private final ChapterLinks chapterLinks;

    public CoolLibParserFactory() {
        this(new DefaultDocumentProvider());
    }

    public CoolLibParserFactory(DocumentProvider documentProvider) {
        this(documentProvider, new CoolLibParagraphProcessor(), new DefaultTextConvector(), new CoollibElementsFormatter(), new CoolLibChapterLinks());
    }

    public CoolLibParserFactory(DocumentProvider documentProvider, ParagraphProcessor paragraphProcessor, TextConvector textConvector, ElementsFormatter elementsFormatter, ChapterLinks chapterLinks) {
        super(CoolLibConfig.HOST);
        this.documentProvider = documentProvider;
        this.paragraphProcessor = paragraphProcessor;
        this.textConvector = textConvector;
        this.elementsFormatter = elementsFormatter;
        this.chapterLinks = chapterLinks;
    }

    @Override
    public Parser createParser() {
        return createBaseParserBuilder()
                .books()
                .withDocumentProvider(documentProvider)
                .authorBooks()
                .selector(CoolLibConfig.AUTHOR_BOOKS_SELECTOR)
                .urlPatterns(CoolLibConfig.AUTHOR_BOOKS_MATCHER)
                .back()
                .seriesBooks()
                .selector(CoolLibConfig.SERIES_BOOKS_SELECTOR)
                .urlPatterns(CoolLibConfig.SERIES_BOOKS_MATCHER)
                .back()
                .and()

                .author()
                .withDocumentProvider(documentProvider)
                .urlPatterns(CoolLibConfig.AUTHOR_MATCHERS)
                .name(CoolLibConfig.AUTHOR_NAME_SELECTOR)
                .and()

                .series()
                .withDocumentProvider(documentProvider)
                .urlPatterns(CoolLibConfig.SERIES_MATCHER)
                .name(CoolLibConfig.SERIES_NAME_SELECTOR)
                .and()

                .bookImage()
                .withDocumentProvider(documentProvider)
                .image(CoolLibConfig.BOOK_IMAGE_SELECTOR)
                .and()

                .book()
                .withDocumentProvider(documentProvider)
                .urlPatters(CoolLibConfig.BOOK_MATCHERS)
                .title(CoolLibConfig.BOOK_TITLE_SELECTOR)
                .description(CoolLibConfig.BOOK_DESCRIPTION_SELECTOR)
                .and()

                .chapters()
                .withDocumentProvider(documentProvider)
                .excludedElements(CoolLibConfig.CHAPTERS_DELETE_ELEMENTS)
                .links(chapterLinks)
                .format(elementsFormatter)
                .chapter()
                .textConvector(textConvector)
                .title(CoolLibConfig.CHAPTER_TITLE_SELECTOR_1, CoolLibConfig.CHAPTER_TITLE_SELECTOR_2)
                .selector(CoolLibConfig.CHAPTER_SELECTOR)
                .paragraph(paragraphProcessor)
                .back()
                .and()
                .build();
    }
}