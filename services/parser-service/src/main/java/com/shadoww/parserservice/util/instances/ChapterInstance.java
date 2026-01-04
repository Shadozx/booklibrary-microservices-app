package com.shadoww.parserservice.util.instances;

import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElements;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
public class ChapterInstance {

    private String title = "";

    private TextElements textElements = new TextElements();

    private int chapterNumber;

    private List<ImageInstance> images = new ArrayList<>();


    public void addTitle(String title) {
        if (!this.title.isEmpty()) {
            this.title += " " + title;
        } else {
            this.title += title;
        }
    }

    public void addTextElement(TextElement element) {
        // to avoid empty multi empty elements
        TextElement lastElement = textElements.getLast();

        if(!Objects.equals(lastElement, element)) {
            textElements.add(element);
        }
    }

    public void addAllTextElements(TextElements elements) {
        if (!elements.isEmpty()) {
            for(var e : elements) {
                addTextElement(e);
            }
        }
    }


    public void addChapterImage(ImageInstance image) {
        if (image != null && this.images.stream().noneMatch(i->i.getFileName().equals(image.getFileName()))) {
            this.images.add(image);
        }
    }

    public void addAllChapterImages(List<ImageInstance> images) {
        for (var i : images) {
            addChapterImage(i);
        }
    }

    private boolean containsElement(TextElement element) {
        return textElements.contains(element);
    }

    public boolean isTitleEmpty() {
        return title == null || title.equals("");
    }

    public boolean isTextEmpty() {
        return textElements.isEmpty();
    }

    public boolean isEmpty() {
        return isTitleEmpty() && isTextEmpty();
    }

    public void addChapterInstance(ChapterInstance chapter) {
        addAllTextElements(chapter.getTextElements());
        addAllChapterImages(chapter.getImages());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChapterInstance that = (ChapterInstance) o;
        return Objects.equals(title, that.title) && Objects.equals(textElements, that.textElements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, textElements);
    }

    @Override
    public String toString() {
        return "ChapterInstance{" +
                "title='" + title + '\'' +
                ", text='{{\n" + textElements + "\n}}" +
                "}";
    }
}