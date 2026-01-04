package com.shadoww.parserservice.util.parser.processor;

import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.provider.DefaultImageProvider;
import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
import com.shadoww.parserservice.util.parser.provider.ImageProvider;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;

import java.util.List;
import java.util.Map;

public class DefaultImageProcessor implements ImageProcessor{

    private final ImageProvider imageProvider;

    private final TextFormatterProvider textFormatterProvider;

    public DefaultImageProcessor() {
        this(new DefaultImageProvider(), new DefaultTextFormatterProvider());
    }

    public DefaultImageProcessor(ImageProvider imageProvider, TextFormatterProvider textFormatterProvider) {
        this.imageProvider = imageProvider;
        this.textFormatterProvider = textFormatterProvider;
    }


    @Override
    public TextElements processImage(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        ImageInstance image = imageProvider.addChapterImage(element);

        current.addChapterImage(image);

        chapterImages.add(image);

        TextElement textElement = textFormatterProvider.formatText(element.attr("src", image.getFileName()), ElementType.Image);

        return new TextElements(List.of(textElement));
    }
}