package com.shadoww.parserservice.util.parser.paragraphprocessor;

import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.parser.processor.DefaultImageProcessor;
import com.shadoww.parserservice.util.parser.processor.ImageProcessor;
import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;

import java.util.List;

public class FourItalkaParagraphProcessor implements ParagraphProcessor {
    private final ImageProcessor imageProcessor;

    private final TextFormatterProvider textFormatterProvider;

    public FourItalkaParagraphProcessor() {
        this(new DefaultImageProcessor(), new DefaultTextFormatterProvider());
    }

    public FourItalkaParagraphProcessor(ImageProcessor imageProcessor, TextFormatterProvider textFormatterProvider) {
        this.imageProcessor = imageProcessor;

        this.textFormatterProvider = textFormatterProvider;
    }

    @Override
    public TextElements getParagraph(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        if (element.tagName().equals("p")) {
            return new TextElements(List.of(textFormatterProvider.formatText(element, ElementType.Paragraph)));
        } else if (element.tagName().equals("img")) {
            return imageProcessor.processImage(element, current, chapterImages);
        }
        return new TextElements(List.of(textFormatterProvider.formatText(element, ElementType.Other)));
    }
}