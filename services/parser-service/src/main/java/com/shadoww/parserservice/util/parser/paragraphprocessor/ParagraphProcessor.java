package com.shadoww.parserservice.util.parser.paragraphprocessor;


import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import org.jsoup.nodes.Element;

import java.util.List;

public interface ParagraphProcessor {

    TextElements getParagraph(Element element, ChapterInstance current, List<ImageInstance> chapterImages);

}
