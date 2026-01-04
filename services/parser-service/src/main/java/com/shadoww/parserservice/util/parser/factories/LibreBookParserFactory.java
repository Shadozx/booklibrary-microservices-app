package com.shadoww.parserservice.util.parser.factories;

import com.shadoww.parserservice.util.parser.chapterlinks.LibreBookChapterLinks;
import com.shadoww.parserservice.util.parser.config.LibreBookConfig;
import com.shadoww.parserservice.util.parser.chapterlinks.ChapterLinks;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.paragraphprocessor.LibreBookParagraphProcessor;
import com.shadoww.parserservice.util.parser.parsers.Parser;
import com.shadoww.parserservice.util.parser.processor.DefaultImageProcessor;
import com.shadoww.parserservice.util.parser.provider.*;


/**
 * Factory class for creating a parser for the LibreBook website (1.librebook.me).
 */
public class LibreBookParserFactory extends AbstractParserFactory {

    private final DocumentProvider documentProvider;

    private final ImageProvider imageProvider;

    private final ParagraphProcessor paragraphProcessor;

    private final ChapterLinks chapterLinks;

    public LibreBookParserFactory() {
        this(new DefaultDocumentProvider());
    }

    public LibreBookParserFactory(DocumentProvider documentProvider) {
        this(documentProvider, new DefaultImageDataProvider());
    }

    public LibreBookParserFactory(DocumentProvider documentProvider,
                                  ImageDataProvider imageDataProvider
    ) {
        this(documentProvider, imageDataProvider, new DefaultTextFormatterProvider());
    }

    public LibreBookParserFactory(DocumentProvider documentProvider,
                                  ImageDataProvider imageDataProvider,
                                  TextFormatterProvider textFormatterProvider
    ) {
        this(documentProvider,
                new DefaultImageProvider(imageDataProvider),
                new LibreBookParagraphProcessor(new DefaultImageProcessor(new DefaultImageProvider(imageDataProvider), textFormatterProvider), textFormatterProvider),
                new LibreBookChapterLinks()
        );
    }

    public LibreBookParserFactory(DocumentProvider documentProvider,
                                  ImageProvider imageProvider,
                                  ParagraphProcessor paragraphProcessor,
                                  ChapterLinks chapterLinks
    ) {
        super(LibreBookConfig.HOST);
        this.documentProvider = documentProvider;
        this.imageProvider = imageProvider;
        this.paragraphProcessor = paragraphProcessor;
        this.chapterLinks = chapterLinks;
    }

    @Override
    public Parser createParser() {

        return createBaseParserBuilder()
                .books()
                .withDocumentProvider(documentProvider)
                .authorBooks()
                .selector(LibreBookConfig.AUTHOR_BOOKS_SELECTOR)
//                .urlPatterns(LibreBookConfig.AUTHOR_BOOKS_MATCHERS)
                .back()
                .and()

                .author()
                .withDocumentProvider(documentProvider)
                .name(LibreBookConfig.AUTHOR_NAME_SELECTOR)
                .urlPatterns(LibreBookConfig.AUTHOR_BOOKS_MATCHERS)
                .biography(LibreBookConfig.AUTHOR_BIOGRAPHY_SELECTOR)
                .excludedElements(LibreBookConfig.AUTHOR_EXCLUDED_ELEMENTS)
                .and()

                .bookImage()
                .withDocumentProvider(documentProvider)
                .withImageProvider(imageProvider)
                .image(LibreBookConfig.BOOK_IMAGE_SELECTOR)
                .and()

                .book()
                .withDocumentProvider(documentProvider)
                .urlPatters(LibreBookConfig.BOOK_MATCHERS)
                .title(LibreBookConfig.BOOK_TITLE_SELECTOR)
                .description(LibreBookConfig.BOOK_DESCRIPTION_SELECTOR)
                .and()

                .chapters()
                .withDocumentProvider(documentProvider)
                .excludedElements(LibreBookConfig.CHAPTERS_EXCLUDED_ELEMENTS)
                .unwrapElements(LibreBookConfig.CHAPTER_ELEMENTS_TO_UNWRAP)
                .links(chapterLinks)
                .chapter()
                .selector(LibreBookConfig.CHAPTER_SELECTOR)
                .title(LibreBookConfig.CHAPTER_TITLE_SELECTOR)
                .paragraph(paragraphProcessor)
                .text(LibreBookConfig.CHAPTER_TEXT_SELECTOR)
                .back()
                .and()
                .build();
    }
}