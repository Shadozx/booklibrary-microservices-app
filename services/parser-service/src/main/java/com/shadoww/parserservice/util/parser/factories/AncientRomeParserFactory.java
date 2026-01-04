package com.shadoww.parserservice.util.parser.factories;

import com.shadoww.parserservice.util.parser.chapterlinks.AncientRomeChapterLinks;
import com.shadoww.parserservice.util.parser.chapterlinks.ChapterLinks;
import com.shadoww.parserservice.util.parser.config.AncientRomeConfig;
import com.shadoww.parserservice.util.parser.elementsformatter.AncientRomeElementsFormatter;
import com.shadoww.parserservice.util.parser.elementsformatter.ElementsFormatter;
import com.shadoww.parserservice.util.parser.paragraphprocessor.AncientRomeParagraphProcessor;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.parsers.Parser;
import com.shadoww.parserservice.util.parser.provider.AuthentificatedProxyDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;

/**
 * Factory class for creating a parser for the AncientRome website (ancientrome.ru).
 */
public class AncientRomeParserFactory extends AbstractParserFactory {

    private final DocumentProvider documentProvider;
    private final ParagraphProcessor paragraphProcessor;

    private final ElementsFormatter elementsFormatter;

    private final ChapterLinks chapterLinks;

    public AncientRomeParserFactory() {
        this(new AuthentificatedProxyDocumentProvider());
    }

    public AncientRomeParserFactory(DocumentProvider documentProvider) {
        this(documentProvider, new AncientRomeParagraphProcessor(), new AncientRomeElementsFormatter(), new AncientRomeChapterLinks());
    }

    public AncientRomeParserFactory(DocumentProvider documentProvider, ParagraphProcessor paragraphProcessor, ElementsFormatter elementsFormatter, ChapterLinks chapterLinks) {
        super(AncientRomeConfig.HOST);
        this.documentProvider = documentProvider;
        this.paragraphProcessor = paragraphProcessor;
        this.elementsFormatter = elementsFormatter;
        this.chapterLinks = chapterLinks;
    }

    @Override
    public Parser createParser() {
        return createBaseParserBuilder()
                .books()
                .withDocumentProvider(documentProvider)
                .authorBooks()
                .urlPatterns(AncientRomeConfig.AUTHOR_BOOKS_MATCHER)
                .selector(AncientRomeConfig.AUTHOR_BOOKS_SELECTOR)
                .back()
                .and()

                .author()
                .withDocumentProvider(documentProvider)
                .name(AncientRomeConfig.AUTHOR_NAME_SELECTOR)
                .biography(AncientRomeConfig.AUTHOR_BIOGRAPHY_SELECTOR)
                .and()

                .bookImage()
                .withDocumentProvider(documentProvider)
                .image(AncientRomeConfig.BOOK_IMAGE_SELECTOR)
                .and()

                .book()
                .withDocumentProvider(documentProvider)
                .urlPatters(AncientRomeConfig.BOOK_MATCHERS)
                .title(AncientRomeConfig.BOOK_TITLE_SELECTOR)
                .description(AncientRomeConfig.BOOK_DESCRIPTION_SELECTOR)
                .and()

                .chapters()
                .withDocumentProvider(documentProvider)
                .format(elementsFormatter)
                .links(chapterLinks)
                .excludedElements(AncientRomeConfig.CHAPTER_EXCLUDED_ELEMENTS)
                .unwrapElements(AncientRomeConfig.CHAPTER_ELEMENTS_TO_UNWRAP)
                .chapter()
                .title(AncientRomeConfig.CHAPTER_TITLE_SELECTOR)
                .selector(AncientRomeConfig.CHAPTER_SELECTOR)
                .paragraph(paragraphProcessor)
                .back()
                .and()
                .build();
    }
}