package com.shadoww.parserservice.util.parser.processor;


import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import org.jsoup.nodes.Element;

import java.util.List;

public interface ImageProcessor {
    TextElements processImage(Element element, ChapterInstance current, List<ImageInstance> chapterImages);
}
