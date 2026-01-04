package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;

import java.util.List;
import java.util.function.Predicate;

public class TableTagProcessor implements TagProcessor {

    private final TextFormatterProvider textFormatterProvider;
    private final Predicate<Element> condition;

    public TableTagProcessor(TextFormatterProvider textFormatterProvider) {
        this(textFormatterProvider, TagProcessorPredicates.tag("table"));
    }

    public TableTagProcessor(TextFormatterProvider textFormatterProvider, Predicate<Element> condition) {
        this.textFormatterProvider = textFormatterProvider;
        this.condition = condition;
    }


    @Override
    public boolean supports(Element element) {
        return condition.test(element);
    }

    @Override
    public TextElements process(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        TextElements textElements = new TextElements();

        // Обробка прямого тексту в <table> (не в <td>)
        if (!element.ownText().isBlank()) {
            Element pseudoParagraph = new Element("p").text(element.ownText());
            textElements.add(textFormatterProvider.formatText(pseudoParagraph, ElementType.Paragraph));
        }

        // Обробка всіх <td> у таблиці
        for (Element td : element.select("td")) {
            td.clearAttributes();
            textElements.add(textFormatterProvider.formatText(td.clearAttributes(), ElementType.Paragraph));
        }
        return textElements;
    }
}
