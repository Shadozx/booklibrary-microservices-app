package com.shadoww.parserservice.util.parser.factories;


import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.parser.config.FourItalkaConfig;
import com.shadoww.parserservice.util.parser.textconvector.TextConvector;
import com.shadoww.parserservice.util.parser.paragraphprocessor.FourItalkaParagraphProcessor;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.parsers.Parser;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;

import javax.print.Doc;
import java.util.List;

/**

 Factory class for creating a parser for the 4italka website (4italka.su).
 */
public class FourItalkaParserFactory extends AbstractParserFactory {

    private final DocumentProvider documentProvider;
    private final ParagraphProcessor paragraphProcessor;
    private final TextConvector textConvector;

    public FourItalkaParserFactory(DocumentProvider documentProvider) {
        super(FourItalkaConfig.HOST);
        this.documentProvider = documentProvider;
        this.paragraphProcessor = new FourItalkaParagraphProcessor();
        this.textConvector = (chapterInstances, element) -> {
            ChapterInstance prev = !chapterInstances.isEmpty() ? chapterInstances.pollLast() : new ChapterInstance();
            if (element.text().matches("\\d+")) {
//                prev.addTextElement(ParserHelper.formatText(element, ElementType.Paragraph));
                chapterInstances.add(prev);
            } else if (!prev.isTitleEmpty() && prev.isTextEmpty()) {
                prev.addTitle(element.text());
                chapterInstances.add(prev);
            } else {
                chapterInstances.add(prev);
                ChapterInstance current = new ChapterInstance();
                current.addTitle(element.text());
                chapterInstances.add(current);
            }
        };
    }

    @Override
    public Parser createParser() {
        return createBaseParserBuilder()
                .books()
                .authorBooks()
                .urlPatterns(FourItalkaConfig.AUTHOR_BOOKS_MATCHER)
                .selector(FourItalkaConfig.AUTHOR_BOOKS_SELECTOR)
                .back()
                .and()
                .book()
                .urlPatters(FourItalkaConfig.BOOK_MATCHERS)
                .title(FourItalkaConfig.BOOK_TITLE_SELECTOR)
                .description(FourItalkaConfig.BOOK_DESCRIPTION_SELECTOR)
                .and()
                .chapters()
                .links((bookUrl, main) -> List.of(bookUrl.contains("fulltext.htm") ? bookUrl : bookUrl.replace(".htm", "fulltext.htm")))
                .chapter()
                .title(FourItalkaConfig.CHAPTER_TITLE_SELECTOR)
                .selector(FourItalkaConfig.CHAPTER_SELECTOR)
                .textConvector(textConvector)
                .paragraph(paragraphProcessor)
                .back()
                .and()
                .build();
    }
}
