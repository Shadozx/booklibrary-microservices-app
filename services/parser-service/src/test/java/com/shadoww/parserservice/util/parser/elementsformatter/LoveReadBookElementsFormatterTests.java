package com.shadoww.parserservice.util.parser.elementsformatter;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoveReadBookElementsFormatterTests {

    private final LoveReadBookElementsFormatter formatter = new LoveReadBookElementsFormatter();

    @Test
    void format_shouldWrapTextInParagraphsAndPreserveElements() {
        String html = """
                    <div class="main">
                        Фото з зображенням...
                        <div class="description">
                            На даному фото зображено...
                            Тож можемо зробити висновок автор хотів показати...
                            <p>Це вже готовий параграф</p>
                            <i>курсив</i>
                            Тексту ще трохи
                        </div>
                        <div class="another">Інший текст</div>
                    </div>
                    <h2>Заголовок</h2>
                """;

        Document doc = Jsoup.parse(html);
        Elements inputElements = doc.body().children();

        Elements formatted = formatter.format(inputElements);

        // Очікуємо:
        // 1. <p>Фото з зображенням...</p>
        // 2. <div class="description"> з обгорнутим текстом + збереженими тегами
        // 3. <div class="another"> з обгорнутим текстом
        // 4. <h2>Заголовок</h2>

        System.out.println(formatted);

        System.out.println("=".repeat(10));
        for (var e : formatted) {
            System.out.println(e);
            System.out.println("-----");
        }
        assertEquals(4, formatted.size());

        Element imageText = formatted.get(0);

        assertEquals("p", imageText.tagName());
        assertTrue(imageText.text().contains("Фото з зображенням"));

        Element divDescription = formatted.get(1);

        assertEquals("div", divDescription.tagName());
        assertEquals("description", divDescription.className());
        assertEquals(4, divDescription.childrenSize());


        Element firstParagraph = divDescription.child(0);
        System.out.println(firstParagraph);
        assertEquals("p", firstParagraph.tagName());
        assertTrue(firstParagraph.text().contains("На даному фото"));


        assertEquals("p", firstParagraph.tagName());
        assertTrue(firstParagraph.text().contains("Тож можемо"));

        Element secondParagraph = divDescription.child(1);
        System.out.println(secondParagraph);

        assertEquals("p", secondParagraph.tagName());
        assertTrue(secondParagraph.text().contains("Це вже готовий"));


        Element i = divDescription.child(2);
        assertEquals("i", i.tagName());
        assertTrue(i.text().contains("курсив"));

        Element lastParagraph = divDescription.child(3);

        assertEquals("p", lastParagraph.tagName());
        assertTrue(lastParagraph.text().contains("Тексту ще трохи"));

        Element divAnother = formatted.get(2);
        assertEquals("div", divAnother.tagName());
        assertEquals("another", divAnother.className());

        Element childPDiv = divAnother.child(0);
        assertEquals("p", childPDiv.tagName());
        assertEquals("Інший текст", childPDiv.text());

        Element h2 = formatted.get(3);

        assertEquals("h2", h2.tagName());
        assertEquals("Заголовок", h2.text());
    }

    @Test
    void format_shouldIgnoreEmptyDivs() {
        String html = "<div class=\"empty\"></div>";

        Document doc = Jsoup.parse(html);
        Elements inputElements = doc.body().children();
        Elements result = formatter.format(inputElements);

        assertEquals(1, result.size()); // Додається порожній div
        assertEquals("div", result.get(0).tagName());
        assertTrue(result.get(0).text().isBlank());
    }


    @Test
    void format_shouldNotDuplicateReadyParagraphs() {
        String html = "<div><p>Готовий параграф</p></div>";

        Document doc = Jsoup.parse(html);
        Elements result = formatter.format(doc.body().children());

        assertEquals(1, result.size());
        Element div = result.get(0);
        assertEquals("div", div.tagName());

        Element p = div.child(0);
        assertEquals("p", p.tagName());
        assertEquals("Готовий параграф", p.text());
    }

    @Test
    void format_shouldWrapTextAroundElementsCorrectly() {
        String html = """
                    <div>
                        <div>
                            Початок
                            <i>курсив</i>
                            Кінець
                        </div>
                    </div>
                """;

        Document doc = Jsoup.parse(html);
        Elements result = formatter.format(doc.body().children());

        assertEquals(1, result.size());
        Element div = result.get(0);

        assertEquals(3, div.childrenSize());

        Element p1 = div.child(0);
        assertEquals("p", p1.tagName());
        assertTrue(p1.text().contains("Початок"));

        Element i = div.child(1);
        assertEquals("i", i.tagName());
        assertEquals("курсив", i.text());

        Element p2 = div.child(2);
        assertEquals("p", p2.tagName());
        assertTrue(p2.text().contains("Кінець"));
    }

    @Test
    void format_shouldHandleNestedDivsCorrectly() {
        String html = """
                    <div class="level1">
                        <div class="level2">
                            Рівень 2
                            <div class="level3">Рівень 3</div>
                        </div>
                    </div>
                """;

        Document doc = Jsoup.parse(html);
        Elements result = formatter.format(doc.body().children());

        // result має лише оброблені дочірні елементи div.level1
        assertEquals(1, result.size());
        Element level2 = result.get(0);
        assertEquals("div", level2.tagName());
        assertEquals("level2", level2.className());

        Element p = level2.child(0);
        assertEquals("p", p.tagName());
        assertTrue(p.text().contains("Рівень 2"));

        Element level3 = level2.child(1);
        assertEquals("div", level3.tagName());
        assertEquals("level3", level3.className());
        assertEquals("Рівень 3", level3.text());
    }

    @Test
    void format_shouldWrapTextBeforeAndAfterInnerDivs() {
        String html = """
                    <div>
                        <div class="main">
                            Заголовок
                            <div class="sub">Вміст</div>
                            Після
                        </div>
                    </div>
                """;

        Document doc = Jsoup.parse(html);
        Elements result = formatter.format(doc.body().children());

        System.out.println(result);
        // Очікуємо 1 елемент - div.main
        assertEquals(1, result.size());

        Element mainDiv = result.get(0);
        assertEquals("div", mainDiv.tagName());
        assertEquals("main", mainDiv.className());

        // Усередині div.main маємо 3 дітей: <p>Заголовок</p>, <div class="sub">...</div>, <p>Після</p>
        assertEquals(3, mainDiv.children().size());

        Element p1 = mainDiv.child(0);
        assertEquals("p", p1.tagName());
        assertTrue(p1.text().contains("Заголовок"));

        Element sub = mainDiv.child(1);
        assertEquals("div", sub.tagName());
        assertEquals("sub", sub.className());
        // Усередині sub буде Вміст
        assertTrue(sub.text().contains("Вміст"));

        Element p2 = mainDiv.child(2);
        assertEquals("p", p2.tagName());
        assertTrue(p2.text().contains("Після"));
    }

    @Test
    void format_shouldIgnoreNonDivElementsAndKeepThemAsIs() {
        String html = "<section><p>Section content</p></section>";

        Document doc = Jsoup.parse(html);
        Elements result = formatter.format(doc.body().children());

        assertEquals(1, result.size());
        Element section = result.get(0);
        assertEquals("section", section.tagName());
        assertEquals("Section content", section.text());
    }
}
