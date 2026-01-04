package com.shadoww.parserservice.util.parser.textconvector;

import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;

import java.util.Deque;

public class DefaultTextConvector implements TextConvector {

    private final TextFormatterProvider textFormatterProvider;

    public DefaultTextConvector() {
        this(new DefaultTextFormatterProvider());
    }

    public DefaultTextConvector(TextFormatterProvider textFormatterProvider) {
        this.textFormatterProvider = textFormatterProvider;
    }

    @Override
    public void transform(Deque<ChapterInstance> chapterInstances, Element el) {
        ChapterInstance prev = !chapterInstances.isEmpty() ? chapterInstances.pollLast() : new ChapterInstance();
        if (el.text().matches("\\d+")) {
            prev.addTextElement(textFormatterProvider.formatText(el, ElementType.Paragraph));
            chapterInstances.add(prev);
        } else if (!prev.isTitleEmpty() && prev.isTextEmpty()) {
            prev.addTitle(el.text());
            chapterInstances.add(prev);
        } else {
            chapterInstances.add(prev);
            ChapterInstance current = new ChapterInstance();
            current.addTitle(el.text());
            chapterInstances.add(current);
        }
    }
}
