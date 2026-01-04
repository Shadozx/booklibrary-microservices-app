package com.shadoww.parserservice.util.parser.factories;

import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.parser.config.MiliteraConfig;
import com.shadoww.parserservice.util.parser.textconvector.TextConvector;
import com.shadoww.parserservice.util.parser.paragraphprocessor.MiliteraParagraphProcessor1;
import com.shadoww.parserservice.util.parser.paragraphprocessor.MiliteraParagraphProcessor2;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.parsers.Parser;
import com.shadoww.parserservice.util.instances.ChapterInstance;
//import com.shadoww.parserservice.util.parser.parsers.ParserHelper;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import org.jsoup.nodes.Element;

import java.util.ArrayList;
import java.util.List;

/**
 * Factory class for creating a parser for the Militera website (militera.lib).
 */
public class MiliteraParserFactory extends AbstractParserFactory {

    private final DocumentProvider documentProvider;
    private final ParagraphProcessor paragraphProcessor1;
    private final ParagraphProcessor paragraphProcessor2;
    private final TextConvector textConvector;

    public MiliteraParserFactory(DocumentProvider documentProvider) {
        super(MiliteraConfig.HOST);
        this.documentProvider = documentProvider;
        this.paragraphProcessor1 = new MiliteraParagraphProcessor1();
        this.paragraphProcessor2 = new MiliteraParagraphProcessor2();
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
                .book()
                .urlPatters(MiliteraConfig.BOOK_MATCHERS)
                .title(MiliteraConfig.BOOK_TITLE_SELECTOR)
                .description(MiliteraConfig.BOOK_DESCRIPTION_SELECTOR)
                .and()
                .chapters()
                .excludedElements(MiliteraConfig.CHAPTERS_DELETE_ELEMENTS)
                .chapter()
                .links((bookUrl, main) -> {
                    Element content = main.select("div.cont").first();
                    if (content == null) {
                        return List.of();
                    }
                    return content.select(MiliteraConfig.CHAPTERS_LINKS_SELECTOR)
                            .stream()
                            .map(el -> el.absUrl("href"))
                            .distinct()
                            .toList();
                })
                .selector(MiliteraConfig.CHAPTER_SELECTOR_1)
                .title(MiliteraConfig.CHAPTER_TITLE_SELECTOR_1)
                .paragraph(paragraphProcessor1)
                .back()
                .chapter()
                .links((bookUrl, main) -> {
                    Element nfor = main.select("#nfor").first();
                    if (nfor != null) {
                        Element html = nfor.select(MiliteraConfig.CHAPTER_LINKS_SELECTOR_2).first();
                        if (html != null) {
                            String book = html.absUrl("href");
                            return new ArrayList<>(List.of(book));
                        }
                    }
                    return List.of();
                })
                .title(MiliteraConfig.CHAPTER_TITLE_SELECTOR_2)
                .selector(MiliteraConfig.CHAPTER_SELECTOR_2)
                .textConvector(textConvector)
                .paragraph(paragraphProcessor2)
                .back()
                .and()
                .build();
    }
}