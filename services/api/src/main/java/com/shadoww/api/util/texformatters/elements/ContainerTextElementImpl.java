package com.shadoww.api.util.texformatters.elements;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.shadoww.api.util.texformatters.types.ElementType;

import java.util.*;
import java.util.stream.Collectors;

public abstract class ContainerTextElementImpl extends AbstractTextElement implements ContainerTextElement, FlaggableTextElement {
    protected final List<TextElement> children;

    protected ContainerTextElementImpl(ElementType type) {
        super(type);
        this.children = new ArrayList<>();
    }


    @Override
    public void addChild(TextElement child) {
        if (child != null) {
            children.add(child);
        }
    }

    public void addText(String text) {
        addChild(new TextElementText(text));
    }

    @Override
    public List<TextElement> getChildren() {
        return new ArrayList<>(children);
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
    public String toJson() {
        try {
            Map<String, Object> map = new HashMap<>();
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
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ContainerTextElementImpl)) return false;
        if (!super.equals(o)) return false;
        ContainerTextElementImpl that = (ContainerTextElementImpl) o;
        return Objects.equals(children, that.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), children);
    }

    @Override
    public String toString() {
        return toJson();
    }
}