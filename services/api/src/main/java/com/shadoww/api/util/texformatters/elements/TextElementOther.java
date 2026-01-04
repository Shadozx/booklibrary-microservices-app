package com.shadoww.api.util.texformatters.elements;

import com.shadoww.api.util.texformatters.types.ElementType;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

public class TextElementOther extends ContainerTextElementImpl {

    public TextElementOther() {
        super(ElementType.Other);
    }

    public TextElementOther(String text) {
        super(ElementType.Other);
        if (text != null) addAttribute("text", text);
    }

    @Override
    public String html() {
        Document html = Jsoup.parse("");
        Element e = html.appendElement("div");
        if (flags() != null) e.attr("class", flags());
        String text = attr("text");
        if (text != null) e.html(text);
        return e.toString();
    }
}