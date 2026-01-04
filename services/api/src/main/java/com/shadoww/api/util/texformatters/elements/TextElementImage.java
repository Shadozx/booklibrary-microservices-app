package com.shadoww.api.util.texformatters.elements;

import com.shadoww.api.util.texformatters.types.ElementType;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

public class TextElementImage extends AbstractTextElement implements FlaggableTextElement {
    public TextElementImage(String filename) {
        super(ElementType.Image);
        if (filename != null) addAttribute("filename", filename);
    }

    @Override
    public void addFlag(String flag) {
        if (flag == null || flag.trim().isEmpty()) return;
        String currentFlags = attributes.getOrDefault("flags", "");
        if (!currentFlags.contains(flag)) {
            attributes.put("flags", currentFlags.isEmpty() ? flag : currentFlags + " " + flag);
        }
    }

    @Override
    public String flags() {
        return attributes.get("flags");
    }

    @Override
    public String html() {
        Document html = Jsoup.parse("");
        Element e = html.appendElement("img")
                .attr("src", attr("filename"))
                .attr("loading", "lazy");
        if (flags() != null) e.attr("class", flags());
        return e.toString();
    }
}