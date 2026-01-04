package com.shadoww.parserservice.util.parser.provider;

import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.types.ElementType;
import org.jsoup.nodes.Element;

public interface TextFormatterProvider {
    TextElement formatText(Element element, ElementType type);
}
