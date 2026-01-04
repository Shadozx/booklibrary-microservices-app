package com.shadoww.api.util.texformatters.elements;

import com.shadoww.api.util.texformatters.elements.TextElement;

import java.util.List;

public interface ContainerTextElement extends TextElement {
    void addChild(TextElement child);

    void addFlag(String flag);

    List<TextElement> getChildren();
}