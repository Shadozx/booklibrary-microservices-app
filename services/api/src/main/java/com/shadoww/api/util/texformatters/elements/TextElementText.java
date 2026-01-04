package com.shadoww.api.util.texformatters.elements;

import com.shadoww.api.util.texformatters.types.ElementType;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.TextNode;

import java.util.Objects;

public class TextElementText extends AbstractTextElement {
    public TextElementText(String text) {
        super(ElementType.Text);
        if (text != null) addAttribute("text", text);
    }

    public String text() {
        return attr("text");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TextElementText)) return false;
        if (!super.equals(o)) return false;
        TextElementText that = (TextElementText) o;
        return Objects.equals(text(), that.text());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), text());
    }

    @Override
    public String html() {
        String text = attr("text");
        return text != null ? Jsoup.parse(text).text() : "";
    }

}