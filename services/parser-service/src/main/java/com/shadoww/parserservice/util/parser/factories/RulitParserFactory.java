package com.shadoww.parserservice.util.parser.factories;

import com.shadoww.parserservice.util.parser.config.RulitConfig;
import com.shadoww.parserservice.util.parser.exepction.ParsingException;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.paragraphprocessor.RulitParagraphProcessor;
import com.shadoww.parserservice.util.parser.parsers.Parser;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.util.stream.IntStream;

/**
 * Factory class for creating a parser for the Rulit website (www.rulit.me).
 */
public class RulitParserFactory extends AbstractParserFactory {

    private final DocumentProvider documentProvider;
    private final ParagraphProcessor paragraphProcessor;

    public RulitParserFactory(DocumentProvider documentProvider) {
        super(RulitConfig.HOST);
        this.documentProvider = documentProvider;
        this.paragraphProcessor = new RulitParagraphProcessor();
    }

    @Override
    public Parser createParser() {
        return createBaseParserBuilder()
                .books()
                .authorBooks()
                .urlPatterns(RulitConfig.AUTHOR_BOOKS_MATCHER)
                .selector(RulitConfig.AUTHOR_BOOKS_SELECTOR)
                .back()
                .seriesBooks()
                .urlPatterns(RulitConfig.SERIES_BOOKS_MATCHER)
                .selector(RulitConfig.SERIES_BOOKS_SELECTOR)
                .back()
                .and()
                .author()
                .urlPatterns(RulitConfig.AUTHOR_MATCHERS)
                .name(RulitConfig.AUTHOR_NAME_SELECTOR)
                .and()
                .bookImage()
                .image(RulitConfig.BOOK_IMAGE_SELECTOR)
                .and()
                .book()
                .urlPatters(RulitConfig.BOOK_MATCHERS)
                .title(RulitConfig.BOOK_TITLE_SELECTOR)
                .description(RulitConfig.BOOK_DESCRIPTION_SELECTOR)
                .and()
                .chapters()
                .links((bookUrl, main) -> {
                    String readUrl = bookUrl.replace("download", RulitConfig.CHAPTERS_LINKS_READ_URL_SUFFIX).replace(".html", "");
                    String lastLink = readUrl + "-10000.html";
                    Document lastPage = documentProvider.getDocument(lastLink);
                    if (lastPage == null) {
                        throw new ParsingException("Failed to fetch last page for chapters: " + lastLink);
                    }
                    Element elementAmount = lastPage.select(RulitConfig.CHAPTERS_LINKS_SELECTOR).first();
                    if (elementAmount == null) {
                        throw new ParsingException("Page is not valid to parse for chapters: " + lastLink);
                    }
                    int amount = Integer.parseInt(elementAmount.text());
                    return IntStream.range(1, amount + 1)
                            .mapToObj(i -> readUrl + "-" + i + ".html")
                            .toList();
                })
                .excludedElements(RulitConfig.CHAPTERS_DELETE_ELEMENTS)
                .chapter()
                .title(RulitConfig.CHAPTER_TITLE_SELECTOR)
                .selector(RulitConfig.CHAPTER_SELECTOR)
                .paragraph(paragraphProcessor)
                .back()
                .and()
                .build();
    }
}