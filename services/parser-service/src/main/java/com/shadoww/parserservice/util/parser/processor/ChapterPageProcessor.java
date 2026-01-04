package com.shadoww.parserservice.util.parser.processor;

import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.helper.ContentCleaner;
import com.shadoww.parserservice.util.parser.interfaces.ChapterSelectorSwitcher;
import com.shadoww.parserservice.util.parser.elementsformatter.ElementsFormatter;
import com.shadoww.parserservice.util.parser.interfaces.FilterElements;
import com.shadoww.parserservice.util.parser.textconvector.TextConvector;
import com.shadoww.parserservice.util.parser.provider.*;
import com.shadoww.parserservice.util.parser.selectors.ChapterSelector;
import com.shadoww.parserservice.util.parser.selectors.ChapterSelectors;
import com.shadoww.parserservice.util.parser.statistics.ChapterParserStatistics;
import lombok.Getter;
import lombok.Setter;
import org.jsoup.nodes.Comment;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class ChapterPageProcessor {

    @Setter
    private ChapterSelectors chapterSelectors;

    @Setter
    @Getter
    private List<ImageInstance> chapterImages;

    @Setter
    private DocumentProvider documentProvider = new DefaultDocumentProvider();

    @Setter
    private ImageProvider chapterImageProvider = new DefaultImageProvider();

    @Setter
    private TextFormatterProvider textFormatterProvider = new DefaultTextFormatterProvider();

    @Setter
    private ChapterParserStatistics statistics;

    private ContentCleaner contentCleaner;

    public ChapterPageProcessor() {
        this.statistics = new ChapterParserStatistics();
    }

    public List<ChapterInstance> process(String url) throws IOException {
        System.out.println("Parsed link: " + url);

        Document page = documentProvider.getDocument(url);

        return process(page);
//        // видаляємо не потрібні елементи
//        removeUnnecessaryElements(page);
//
//        // розкриваємо елементи
//        unwrapElements(page);
//
//        List<ChapterInstance> parsedChaptersInstances = getChapterInstances(chapterSelectors, page);
//
//        if (Objects.isNull(parsedChaptersInstances)) {
//            throw new RuntimeException("Parsing chapter instances were failed!");
//        }
//
//        statistics.addPageParsed();
//
//        return parsedChaptersInstances;
    }

    public List<ChapterInstance> process(Document document) {
        if (Objects.isNull(document)) {
            return new ArrayList<>();
        }

        if (Objects.isNull(chapterSelectors)) {
            throw new IllegalArgumentException("ChapterSelectors cannot be empty");
        }


        // Видаляємо непотрібні елементи
        removeUnnecessaryElements(document);

        // Розкриваємо елементи
        unwrapElements(document);

        List<ChapterInstance> parsedChapterInstances = getChapterInstances(chapterSelectors, document);

        statistics.addPageParsed();


        return parsedChapterInstances;
    }

    private List<ChapterInstance> getChapterInstances(ChapterSelectors chapterSelectors, Document page) {

        if (Objects.isNull(chapterSelectors)) {
            return Collections.emptyList();
        }

        return chapterSelectors.getSelectors()
                .stream()
                .map(selector -> getPage(selector, page))
                .filter(Objects::nonNull)
                .filter(list -> !list.isEmpty())
                .findFirst()
                .orElse(Collections.emptyList());
    }

    private List<ChapterInstance> getPage(ChapterSelector chapterSelector, Document page) {

        removeComments(page);

        String selector = chapterSelector.getSelector();
        if (Objects.isNull(selector)) {
            ChapterInstance instance = extractChapterWithoutSelector(chapterSelector, page);
            List<ChapterInstance> chapterInstances = new ArrayList<>();
            chapterInstances.add(instance);
            return chapterInstances;
        } else {
            return extractChapterWithSelector(chapterSelector, page, selector);
        }
    }

    private void removeComments(Node node) {
        // If the node is a comment, remove it
        if (node instanceof Comment) {
            node.remove();
        }

        // Recursively process child nodes (if any)
        for (Node child : node.childNodes()) {
            removeComments(child);
        }
    }

    private void removeUnnecessaryElements(Document page) {
        if (Objects.nonNull(chapterSelectors.getExcludedElements())) {
            chapterSelectors.getExcludedElements().forEach(e -> page.select(e).remove());
        }
    }

    private void unwrapElements(Document page) {
        if (Objects.nonNull(chapterSelectors.getElementsToUnwrap())) {
            chapterSelectors.getElementsToUnwrap().forEach(e -> page.select(e).unwrap());
        }
    }

    private void validateChapterSelector(ChapterSelector chapterSelector) {
        if (Objects.isNull(chapterSelector.getTitles()) || Objects.isNull(chapterSelector.getTextSelector())) {
            throw new IllegalArgumentException("Chapter selector's element is null: title, text");
        }
    }

    private ChapterInstance extractChapterWithoutSelector(ChapterSelector chapterSelector, Document page) {
        ChapterInstance instance = new ChapterInstance();

        // Отримання заголовку
        chapterSelector.getTitles().stream()
                .map(page::select)
                .map(Elements::first)
                .filter(Objects::nonNull)
                .findFirst()
                .ifPresent(el -> instance.addTitle(el.text()));

        // Отримання тексту
        Elements textElements = page.select(chapterSelector.getTextSelector());

        for (var el : textElements) {
//            statistics.addElement(el);
            statistics.addNode(el);
            TextElements textContent = processParagraph(el, instance, chapterSelector);
            if (Objects.nonNull(textContent)) {
                instance.addAllTextElements(textContent);
            }
        }

        return instance;
    }

    private List<ChapterInstance> extractChapterWithSelector(ChapterSelector chapterSelector, Document page, String selector) {
        Elements elements = page.select(selector);

        // Використання переключальника (switcher)
        ChapterSelectorSwitcher switcher = chapterSelectors.getSwitcher();
        if (Objects.nonNull(switcher) && switcher.switchSelector(elements)) {
            return null;
        }

        // Форматування елементів
        ElementsFormatter formatter = chapterSelectors.getElementsFormatter();
        if (Objects.nonNull(formatter)) {
            elements = formatter.format(elements);
        }

        // Додаткове селектування текстових елементів
        String textSelector = chapterSelector.getTextSelector();
        if (Objects.nonNull(textSelector) && !textSelector.isEmpty()) {
            elements = elements.select(textSelector);
        }

        // Фільтрація елементів
        FilterElements filterElements = chapterSelectors.getFilterElements();
        if (Objects.nonNull(filterElements)) {
            elements = elements.stream()
                    .filter(filterElements::filter)
                    .collect(Collectors.toCollection(Elements::new));
        }

        if (elements.isEmpty()) {
            System.out.println("Elements are empty");
            return new ArrayList<>();
        }

        System.out.println("Page has elements: " + elements.size());
        Deque<ChapterInstance> chapterInstances = new ArrayDeque<>();

        for (Element el : elements) {
            statistics.addNode(el);

            String fullTag = el.tagName() + (el.className().isEmpty() ? "" : "." + el.className());

            if (chapterSelector.getTitles().contains(fullTag)) {
                processTitleElement(chapterSelector, el, chapterInstances);
            } else {
                ChapterInstance current = getOrCreateChapterInstance(chapterInstances);
                TextElements textContent = processParagraph(el, current, chapterSelector);
                if (textContent != null) {
                    current.addAllTextElements(textContent);
                }
                chapterInstances.add(current);
            }
        }

        return new ArrayList<>(chapterInstances);
    }

    private TextElements processParagraph(Element el, ChapterInstance instance, ChapterSelector chapterSelector) {
        return Objects.nonNull(chapterSelector.getParagraphProcessor()) ?
                chapterSelector.getParagraphProcessor().getParagraph(el, instance, this.chapterImages)
                :
                getParagraphText(el, instance);
    }

    private ChapterInstance getOrCreateChapterInstance(Deque<ChapterInstance> chapterInstances) {
        return chapterInstances.isEmpty() ? new ChapterInstance() : chapterInstances.pollLast();
    }

    private void processTitleElement(ChapterSelector chapterSelector, Element el, Deque<ChapterInstance> chapterInstances) {
        TextConvector textConvector = chapterSelector.getTextConvector();
        if (Objects.nonNull(textConvector)) {
            textConvector.transform(chapterInstances, el);
        } else {
            ChapterInstance current = getOrCreateChapterInstance(chapterInstances);
            addTitle(el, current, chapterInstances);
        }
    }

    private void addTitle(Element el, ChapterInstance prev, Deque<ChapterInstance> chapterInstances) {
        List<String> notes = List.of("Примечания", "Примітки");

        String title = el.text();

        if (notes.contains(prev.getTitle()) || el.text().matches("\\d+")) {

            prev.addTextElement(textFormatterProvider.formatText(el, ElementType.Paragraph));

            chapterInstances.add(prev);
        }
        // Якщо поточна глава не містить тексту, оновлюємо її заголовок.
        else if (prev.isTextEmpty()) {
            if (prev.isTitleEmpty()) {
                prev.addTitle(title);
            } else {
                // Якщо вже є заголовок, додаємо нову частину з роздільником.
                prev.addTitle(". " + title);
            }
            chapterInstances.add(prev);
        } else {
            chapterInstances.add(prev);

            ChapterInstance current = new ChapterInstance();

            current.addTitle(title);

            chapterInstances.add(current);

        }

    }

    private TextElements getParagraphText(Element el, ChapterInstance current) {
        if (el.tagName().equals("img")) {
            ImageInstance image = chapterImageProvider.addChapterImage(el);

            current.addChapterImage(image);

            this.chapterImages.add(image);

            TextElement element = textFormatterProvider.formatText(el.attr("src", image.getFileName()), ElementType.Image);

            return new TextElements(List.of(element));
        }

        TextElement element = textFormatterProvider.formatText(el.text(el.text()), ElementType.Paragraph);

        return new TextElements(List.of(element));
    }
}