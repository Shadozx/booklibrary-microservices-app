package com.shadoww.parserservice.util.parser.paragraphprocessor;

import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.processor.DefaultImageProcessor;
import com.shadoww.parserservice.util.parser.processor.ImageProcessor;
import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import com.shadoww.parserservice.util.parser.tagprocessors.TagProcessor;
import com.shadoww.parserservice.util.parser.tagprocessors.TagProcessorFactory;
import org.jsoup.nodes.Element;

import java.util.List;
import java.util.logging.Logger;

public class LoveReadParagraphProcessor implements ParagraphProcessor {

    private static final Logger log = Logger.getLogger(LoveReadParagraphProcessor.class.getName());
    private final List<TagProcessor> processors;

    public LoveReadParagraphProcessor() {
        this(new DefaultImageProcessor(), new DefaultTextFormatterProvider());
    }

    public LoveReadParagraphProcessor(List<TagProcessor> processors) {
        this.processors = processors;
    }

    public LoveReadParagraphProcessor(ImageProcessor imageProcessor, TextFormatterProvider textFormatterProvider) {
        this.processors = new TagProcessorFactory().createProcessors("loveread", imageProcessor, textFormatterProvider, this);
    }

    @Override
    public TextElements getParagraph(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        return processors.stream()
                .filter(p -> p.supports(element))
                .findFirst()
                .map(p -> p.process(element, current, chapterImages))
                .orElseGet(() -> {
                    log.warning("No processor found for element: " + element);
                    return new TextElements();
                });
    }
}