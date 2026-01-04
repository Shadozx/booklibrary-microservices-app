package com.shadoww.api.util.texformatters.elements;

import com.shadoww.api.util.texformatters.types.ElementType;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

public class TextElementQuote extends ContainerTextElementImpl {

    public TextElementQuote() {
        super((ElementType.Quote));
    }

    public TextElementQuote(String text, String author) {
        super(ElementType.Quote);
        if (text != null) addText(text);
        if (author != null) addAttribute("author", author);
    }

//    public void addText(String text) {
//        addChild(new TextElementText(text));
//    }


    @Override
    public String html() {
//        Document html = Jsoup.parse("");
        Element blockquote = new Element("blockquote");
        if (flags() != null) blockquote.attr("class", flags());
//        String text = attr("text");
//        if (text != null) {
//            String[] lines = text.split("\n");
//            for (String line : lines) {
//                blockquote.appendElement("p").html(line);
//            }
//        }
//
        for(var child : children) {
            blockquote.append(child.html());
        }

        String author = attr("author");
        if (author != null) {
            blockquote.appendElement("footer").html(author);
        }
        return blockquote.toString();
    }
}