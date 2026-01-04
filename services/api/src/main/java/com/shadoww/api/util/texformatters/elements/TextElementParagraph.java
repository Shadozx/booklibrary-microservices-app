package com.shadoww.api.util.texformatters.elements;

import com.shadoww.api.util.texformatters.types.ElementType;
import org.jsoup.nodes.Element;

public class TextElementParagraph extends ContainerTextElementImpl {

    public TextElementParagraph() {
        super(ElementType.Paragraph);
    }

    public TextElementParagraph(String text) {
        this();
        addText(text);
    }


    public void addText(String text) {
        addChild(new TextElementText(text));
    }

    @Override
    public String html() {
        Element p = new Element("p");
        if (flags() != null) p.attr("class", flags());
        for (TextElement child : children) {
            p.append(child.html());
        }
        return p.toString();
    }
}
