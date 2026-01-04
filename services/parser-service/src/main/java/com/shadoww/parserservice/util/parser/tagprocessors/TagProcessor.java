package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import org.jsoup.nodes.Element;

import java.util.List;

public interface TagProcessor {

    boolean supports(Element element);

    TextElements process(Element element, ChapterInstance current, List<ImageInstance> chapterImages);
}
