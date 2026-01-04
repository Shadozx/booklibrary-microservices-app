package com.shadoww.parserservice.util.parser.provider;

import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.List;

public interface ImageProvider {

    ImageInstance parseImage(String url) throws IOException;

    ImageInstance addChapterImage(Element el);

    TextElements getParagraphImage(Element el, ChapterInstance current, List<ImageInstance> images);
}
