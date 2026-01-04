package com.shadoww.api.util.texformatters.elements;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shadoww.api.util.texformatters.types.ElementType;
import org.jsoup.nodes.Element;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class TextElementStyled extends ContainerTextElementImpl {
    public enum Style { ITALIC, BOLD, UNDERLINE, STRIKETHROUGH }

    private final Style style;

    public TextElementStyled(Style style) {
        super(ElementType.Styled);
        this.style = style;
    }

    public TextElementStyled(String text, Style style) {
        this(style);
        if (text != null) addChild(new TextElementText(text));
//        addAttribute("style", style.name());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TextElementStyled)) return false;
        if (!super.equals(o)) return false;
        TextElementStyled that = (TextElementStyled) o;
        return style == that.style;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), style);
    }

    @Override
    public String toJson() {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("style", style.name());
            map.put("type", type.name());
            if (!attributes.isEmpty()) {
                map.put("attrs", attributes);
            }
            if (!children.isEmpty()) {
                map.put("children", children.stream().map(TextElement::toJson).collect(Collectors.toList()));
            }

            System.out.println(map);
            return new ObjectMapper().writeValueAsString(map);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize element to JSON: " + e.getMessage(), e);
        }
    }

    @Override
    public String html() {
        String tag = switch (style) {
            case ITALIC -> "i";
            case BOLD -> "b";
            case UNDERLINE -> "u";
            case STRIKETHROUGH -> "s";
        };
        Element e = new Element(tag);
        if (flags() != null) e.attr("class", flags());
        if (!children.isEmpty()) {
            for (TextElement child : children) {
                e.append(child.html());
            }
        } else {
            String text = attr("text");
            if (text != null) e.html(text);
        }
        return e.toString();
    }
}