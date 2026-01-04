package com.shadoww.parserservice.util.parser.factories;

import com.shadoww.parserservice.util.parser.chapterlinks.ChapterLinks;
import com.shadoww.parserservice.util.parser.chapterlinks.LoveReadChapterLinks;
import com.shadoww.parserservice.util.parser.config.LoveReadConfig;
import com.shadoww.parserservice.util.parser.elementsformatter.ElementsFormatter;
import com.shadoww.parserservice.util.parser.elementsformatter.LoveReadBookElementsFormatter;
import com.shadoww.parserservice.util.parser.paragraphprocessor.LoveReadParagraphProcessor;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.parsers.Parser;
import com.shadoww.parserservice.util.parser.processor.DefaultImageProcessor;
import com.shadoww.parserservice.util.parser.processor.ImageProcessor;
import com.shadoww.parserservice.util.parser.provider.*;

/**
 * Factory class for creating a parser for the LoveRead website (loveread.ec).
 */
public class LoveReadParserFactory extends AbstractParserFactory {

    private final DocumentProvider documentProvider;
    private final ImageProvider imageProvider;

    private final ParagraphProcessor paragraphProcessor;

    private final ElementsFormatter bookElementsFormatter;

    private final ChapterLinks chapterLinks;

    public LoveReadParserFactory() {
        this(new DefaultDocumentProvider());
    }


    public LoveReadParserFactory(DocumentProvider documentProvider) {
        this(documentProvider, new DefaultImageDataProvider());
    }

    public LoveReadParserFactory(DocumentProvider documentProvider,
                                 ImageDataProvider imageDataProvider
    ) {
        this(documentProvider, imageDataProvider, new DefaultTextFormatterProvider());
    }

    public LoveReadParserFactory(DocumentProvider documentProvider,
                                 ImageDataProvider imageDataProvider,
                                 TextFormatterProvider textFormatterProvider
    ) {
        this(documentProvider,
                new DefaultImageProvider(imageDataProvider),
                new LoveReadBookElementsFormatter(),
                new LoveReadParagraphProcessor(new DefaultImageProcessor(new DefaultImageProvider(imageDataProvider), textFormatterProvider), textFormatterProvider),
                new LoveReadChapterLinks(documentProvider)
        );
    }

    public LoveReadParserFactory(DocumentProvider documentProvider,
                                 ImageProvider imageProvider,
                                 ElementsFormatter bookElementsFormatter,
                                 ParagraphProcessor paragraphProcessor,
                                 ChapterLinks chapterLinks
    ) {
        super(LoveReadConfig.HOST);
        this.documentProvider = documentProvider;
        this.imageProvider = imageProvider;
        this.bookElementsFormatter = bookElementsFormatter;
        this.paragraphProcessor = paragraphProcessor;
        this.chapterLinks = chapterLinks;
    }


    @Override
    public Parser createParser() {
        return createBaseParserBuilder()
                .bookImage()
                .withDocumentProvider(documentProvider)
                .withImageProvider(imageProvider)
                .image(LoveReadConfig.BOOK_IMAGE_SELECTOR)
                .and()

                .books()
                .withDocumentProvider(documentProvider)
                .authorBooks()
                .selector(LoveReadConfig.AUTHOR_BOOKS_SELECTOR)
                .urlPatterns(LoveReadConfig.AUTHOR_BOOKS_MATCHER)
                .excludedElements(LoveReadConfig.AUTHOR_BOOKS_DELETE_ELEMENTS)
                .back()
                .seriesBooks()
                .urlPatterns(LoveReadConfig.SERIES_BOOKS_MATCHER)
                .selector(LoveReadConfig.SERIES_BOOKS_SELECTOR)
                .back()
                .and()

                .author()
                .withDocumentProvider(documentProvider)
                .name(LoveReadConfig.AUTHOR_NAME_SELECTOR)
                .biography(LoveReadConfig.AUTHOR_BIOGRAPHY_SELECTOR)
                .excludedElements(LoveReadConfig.AUTHOR_EXCLUDED_ELEMENTS)
                .urlPatterns(LoveReadConfig.AUTHOR_MATCHERS)
                .and()

                .series()
                .withDocumentProvider(documentProvider)
                .name(LoveReadConfig.SERIES_NAME_SELECTOR)
                .authorName(LoveReadConfig.SERIES_AUTHOR_NAME_SELECTOR)
                .urlPatterns(LoveReadConfig.SERIES_MATCHER)
                .and()

                .book()
                .withDocumentProvider(documentProvider)
                .urlPatters(LoveReadConfig.BOOK_MATCHERS)
                .scope(LoveReadConfig.BOOK_SCOPE_SELECTOR)
                .excludedElements(LoveReadConfig.BOOK_EXCLUDED_ELEMENTS_SELECTORS)
                .unwrapElements(LoveReadConfig.BOOK_ELEMENTS_TO_UNWRAP)
                .title(LoveReadConfig.BOOK_TITLE_SELECTOR)
                .description(LoveReadConfig.BOOK_DESCRIPTION_SELECTOR)
                .format(bookElementsFormatter)
                .and()

                .chapters()
                .withDocumentProvider(documentProvider)
                .links(chapterLinks)
                .excludedElements(LoveReadConfig.CHAPTERS_EXCLUDED_ELEMENTS)
                .unwrapElements(LoveReadConfig.CHAPTERS_ELEMENTS_TO_UNWRAP)

                .chapter()
                .selector(LoveReadConfig.CHAPTER_SELECTOR_1)
                .title(LoveReadConfig.CHAPTER_TITLE_SELECTOR)
                .text(LoveReadConfig.CHAPTER_TEXT_SELECTOR)
                .paragraph(paragraphProcessor)
                .back()

                .chapter()
                .selector(LoveReadConfig.CHAPTER_SELECTOR_2)
                .title(LoveReadConfig.CHAPTER_TITLE_SELECTOR)
                .text(LoveReadConfig.CHAPTER_TEXT_SELECTOR)
                .paragraph(paragraphProcessor)
                .back()
                .and()
                .build();
    }
}