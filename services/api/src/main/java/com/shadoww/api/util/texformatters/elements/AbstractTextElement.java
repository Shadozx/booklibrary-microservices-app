package com.shadoww.api.util.texformatters.elements;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shadoww.api.util.texformatters.types.ElementType;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public abstract class AbstractTextElement implements TextElement {
    protected final ElementType type;
    protected final Map<String, String> attributes;

    protected AbstractTextElement(ElementType type) {
        this.type = type;
        this.attributes = new HashMap<>();
    }

    @Override
    public boolean hasType(ElementType  type) {
        return this.type.equals(type);
    }

    @Override
    public ElementType getType() {
        return type;
    }

    @Override
    public void addAttribute(String key, String value) {
        if (key == null || value == null) {
            throw new IllegalArgumentException("Key and value cannot be null");
        }
        attributes.put(key, value);
    }

    @Override
    public String attr(String key) {
        return attributes.get(key);
    }

    @Override
    public Map<String, String> attributes() {
        return new HashMap<>(attributes);
    }

    @Override
    public String toJson() {
        try {
            Map<String, Object> map = new HashMap<>();
            map.put("type", type.name());
            if (!attributes.isEmpty()) {
                map.put("attrs", attributes);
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
        if (!(o instanceof AbstractTextElement)) return false;
        AbstractTextElement that = (AbstractTextElement) o;
        return type == that.type && Objects.equals(attributes, that.attributes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, attributes);
    }

    @Override
    public String toString() {
        return toJson();
    }
}