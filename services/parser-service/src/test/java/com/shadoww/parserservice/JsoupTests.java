//package com.shadoww.parserservice;
//
//import com.shadoww.api.util.texformatters.TextFormatter;
//import com.shadoww.api.util.texformatters.types.ElementType;
//import com.shadoww.parserservice.util.formatters.BooksFormatter;
//import com.shadoww.parserservice.util.instances.BookInstance;
//import com.shadoww.parserservice.util.instances.ChapterInstance;
//import com.shadoww.parserservice.util.parser.factories.ParserFactory;
//import com.shadoww.parserservice.util.parser.parsers.Parser;
//import com.shadoww.parserservice.util.parser.parsers.ParserHelper;
//import com.shadoww.parserservice.util.parser.statistics.ChapterParserStatistics;
//import org.jsoup.nodes.Document;
//import org.jsoup.nodes.Element;
//import org.jsoup.nodes.Node;
//import org.jsoup.nodes.TextNode;
//import org.jsoup.parser.Tag;
//import org.jsoup.select.Elements;
//import org.junit.jupiter.api.Test;
//
//import javax.xml.parsers.ParserConfigurationException;
//import java.io.*;
//import java.net.URL;
//import java.util.*;
//
//public class JsoupTests {
//
//    /*public static class ChapterParserStatistics {
//        private int pagesParsed = 0;
//        private int elementsProcessed = 0;
//        private Map<String, Integer> elementCounts = new TreeMap<>();
//
//        public void addPageParsed() {
//            pagesParsed++;
//        }
//
//
//       // Додає елемент і рекурсивно його дочірні елементи до статистики.
//
//        public void addElement(Element el) {
//            elementsProcessed++;
//            addElementRecursive(el);
//        }
//
//        // Рекурсивно обробляє елемент і всі його дочірні елементи.
//        private void addElementRecursive(Element el) {
//            // Отримуємо рядок-ідентифікатор, який включає інформацію про батька (якщо є) і сам елемент.
//            String fullIdentifier = getFullIdentifier(el);
//            elementCounts.put(fullIdentifier, elementCounts.getOrDefault(fullIdentifier, 0) + 1);
//
//        }
//
//
//         // Формує рядок-ідентифікатор у форматі "батько > елемент".
//         // Якщо батьківського елемента немає, повертає лише ідентифікатор поточного елемента.
//        private String getFullIdentifier(Element el) {
//            Element parent = el.parent();
//            if (parent != null) {
//                return getSimpleIdentifier(parent) + " > " + getSimpleIdentifier(el);
//            } else {
//                return getSimpleIdentifier(el);
//            }
//        }
//
//
//        // Формує простий ідентифікатор елемента у форматі: tag#id.class1.class2.
//
//        private String getSimpleIdentifier(Element el) {
//            String identifier = el.tagName();
//            if (el.hasAttr("id") && !el.attr("id").isEmpty()) {
//                identifier += "#" + el.attr("id");
//            }
//            if (el.hasAttr("class") && !el.className().isEmpty()) {
//                List<String> classes = new ArrayList<>(el.classNames());
//                Collections.sort(classes); // Для стабільності порядку
//                identifier += "." + String.join(".", classes);
//            }
//            return identifier;
//        }
//
//        public int getPagesParsed() {
//            return pagesParsed;
//        }
//
//        public int getElementsProcessed() {
//            return elementsProcessed;
//        }
//
//        public Map<String, Integer> getElementCounts() {
//            return elementCounts;
//        }
//
//        @Override
//        public String toString() {
//            StringBuilder sb = new StringBuilder();
//            sb.append("ParserStatistics:\n");
//            sb.append("Pages parsed: ").append(pagesParsed).append("\n");
//            sb.append("Elements processed: ").append(elementsProcessed).append("\n");
//            sb.append("Element counts:\n");
//
//            elementCounts.entrySet().stream()
//                    .sorted(Map.Entry.comparingByKey())
//                    .forEach(entry ->
//                            sb.append("  \"").append(entry.getKey())
//                                    .append("\" : ").append(entry.getValue()).append("\n")
//                    );
//
//            return sb.toString();
//        }
//    }
//*/
//
//
//    @Test
//    public void testRemoveAttr() {
//        Element element = new Element("i").text("bla-bla-bla");
//
//        System.out.println(element.removeAttr("class"));
//    }
//    @Test
//    public void testBody() throws IOException, ParserConfigurationException {
//
//        String bookUrl = "http://flibusta.site/b/792970";
//
//        System.out.println("Start parsing url");
//
//        URL u = new URL(bookUrl);
//
//        Parser parser = ParserFactory.createParserForHost(u.getHost());
//
//        BooksFormatter formatter = new BooksFormatter(null, null);
//
//        System.out.println(u.getHost());
//
//        String readUrl = "http://flibusta.site/b/792970/read";
//
//        Document doc = ParserHelper.getDocument(readUrl);
//
//        System.out.println(doc.baseUri());
//        doc.setBaseUri("https://flibusta.site");
//
//        removeElements(doc);
//
//        replaceElements(doc.getElementById("htmlcontent"));
//
//        if (parser.canParseBook(bookUrl)) {
//            BookInstance bookInstance = formatter.parseBookDetails(parser, bookUrl);
//
//            bookInstance.setBookImage(parser.parseBookImage(bookUrl));
//
//            List<ChapterInstance> chapters = parser.getChapterParser().parse(doc);
//
//            ChapterParserStatistics statistics = parser.getChapterParser().getStatistics();
//
//            System.out.println(statistics);
//
//            ByteArrayOutputStream outputStream = formatter.parseToFb2(bookInstance, chapters);
//
//            writeBookInstance("osobisti_kordoni.fb2", outputStream);
//        }
////        Element main = doc.getElementById("main");
////
////        System.out.println(main.childrenSize());
////        if (main != null) {
////            main.append(htmlContent.html());
////
////            htmlContent.remove();
////        }
////
////        System.out.println(main.childrenSize());
//
////        Element source = Jsoup.parse(
////                        "<div class=\"source\">" +
////                                "<div class=\"inner\">" +
////                                    "<p>text</p>" +
////                                    "<img src=\"image.png\"/>" +
////                                "</div>" +
////                              "</div>/>"
////                )
////                .select(".source").first();
//
////        String text = Files.readString(Path.of("src/test/resources/files/chapter.txt"));
////
////        Element source = Jsoup.parse(text).select(".source").first();
////
////
//////        cleanAndMoveElements(source);
////
////        removeExtraNesting(source, source);
////        System.out.println(source);
//
//    }
//
//    @Test
//    public void testTextFormatter() {
//        Element paragraph = new Element("p");
//        Element i = new Element("i").text("text paragraph");
//
//        paragraph.appendChild(i);
//        System.out.println(TextFormatter.parseToPattern(paragraph, ElementType.Paragraph));
//    }
//
//    @Test
//    public void testPage() throws IOException {
////        Document page = ParserHelper.getDocument("https://coollib.net/b/489485-lutsiy-anney-seneka-moralni-listi-do-lutsiliya/read");
////        Document page= ParserHelper.getDocument("http://flibusta.site/b/605766/read");
////
////        Parser parser = ParserFactory.createFlibustaSiteParser();
////        List<ChapterInstance> chapterInstanceList = parser.getChapterParser().parse(page, new BookInstance());
////        System.out.println(parser.getChapterParser().getStatistics());
//
//        System.out.println(TextFormatter.parseToPattern(new Element("p").appendChild(new Element("i").text("text i")), ElementType.Paragraph));
//        System.out.println(TextFormatter.parseToPattern(new Element("p").appendChild(new Element("i").text("text i")), ElementType.Other));
//
////        page.select("#frd a:not(:empty)").forEach(e-> System.out.println(e.parent().tagName() + " > " + e));
//    }
//    private void writeBookInstance(String fileName, OutputStream outputStream) {
//
//        try (BufferedWriter writer = new BufferedWriter(new FileWriter("src/test/resources/books/" + fileName, true))) {
//
//            writer.write(outputStream.toString());
//            System.out.println("Текст успішно додано до файлу: " + fileName);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//
//    public void removeElements(Document doc) {
//        doc.select("div[id^=page_id_target_Section]").remove();
//
//        doc.getElementById("content-top").remove();
//        doc.select(".breadcrumb").remove();
//    }
//    public void replaceElements(Element element) {
//
//        if(element == null) {
//            System.out.println("Element is null");
//            return;
//        }
//
//        Elements paragraphs = element.select(
//                "p:not([class]):not(*:has(strong))," +
//                        " p.BulletDig, p.CENTER:not(:has(*)), " +
//                        "p.Snoska, " +
//                        "p.New-page, " +
//                        "p[class^=para-style-override-]:not(.para-style-override-1)"
//        );
//
//        for (Element paragraph : paragraphs) {
//            Element newElement = new Element("p")
//                    .addClass("book")
//                    .text(paragraph.text());
//
//            paragraph.replaceWith(newElement);
//        }
//
//        paragraphs = element.select("p.insert, p.Citate-sign, p.Lit, p.No-ParagraphProcessor-Style, p.para-style-override-1:not(*:has(img))");
//
//        for (Element paragraph : paragraphs) {
//            Element newElement = new Element("p")
//                    .addClass("book");
//
//            Element innerElement = new Element("i")
//                    .text(paragraph.text());
//
//            newElement.appendChild(innerElement);
//
//            System.out.println(newElement);
//            paragraph.replaceWith(newElement);
//        }
//
//        System.out.println("reformed to i");
//
////        Elements styleElements = element.select("p:not([class]):has(strong)");
////        System.out.println(styleElements.size());
////
////        for(Element styleElement : styleElements) {
////            Element newElement = new Element("p")
////                    .addClass("book");
////
////            Element innerElement = new Element(styleElement.tagName())
////                    .text(styleElement.text());
////
////            newElement.appendChild(innerElement);
////
////            styleElement.replaceWith(newElement);
////        }
////
////        System.out.println("reformed to p.book with inner tag");
//
//        Elements headings = element.select("h2, h4, h5, h6, p.Head4, p:not([class]):has(strong)");
//
//        for (Element heading : headings) {
//            // Створення нового елемента <p><b>...</b></p>
////            System.out.println(heading);
//            Element newElement = new Element("p")
//                    .addClass("book");
//
//            Element innerElement = new Element("b")
//                    .text(heading.text());
//
//            newElement.appendChild(innerElement);
//            System.out.println(newElement);
//
//            heading.replaceWith(newElement);
//        }
//
//        headings = element.select("h1, h3");
//
//        for (Element heading : headings) {
//            // Створення нового елемента <p><b>...</b></p>
//            Element newElement = new Element("h3")
//                    .addClass("book")
//                    .text(heading.text());
//
//            heading.replaceWith(newElement);
//        }
//
//        Elements divs = element.select("div.footnotes, div.footnote, div.Basic-Text-Frame, span.Basic-Text-Frame, span:not(*:has(img)), a.footnote-link, p.para-style-override-1:has(img)");
//
//        for (Element div : divs) {
//            div.unwrap();
//        }
//
//        System.out.println("unwrapped divs");
//
//        Elements toUnwrapImageElements = element.select("div:not([id]):not([class]):has(img), p.CENTER:has(img), span:has(img)");
//
//        for (Element el : toUnwrapImageElements) {
//
//            Element newElement = new Element("center").append(el.html());
//            el.replaceWith(newElement);
//        }
//
//        System.out.println("unwrapped images");
//
//        element.unwrap();
//    }
//
//    public void removeExtraNesting(Element element, Element root) {
//        if ("p".equals(element.tagName())) {
//            processParagraphPreservePlace(element);
//            return;
//        }
//
//        // Рекурсивно проходимо дітей
//        for (Element child : new ArrayList<>(element.children())) {
//            removeExtraNesting(child, root);
//        }
//
//        // Якщо елемент (крім кореня) є чистою обгорткою (має дітей, але не має власного тексту),
//        // його можна розпаковувати.
//        if (!element.equals(root) && element.children().size() > 0) {
//            element.unwrap();
//        }
//    }
//
//    // Метод, який обробляє тег <p>:
//// - «Розплющує» вміст, щоб отримати список вузлів (текст та <img>),
//// - створює нові <p> для текстових фрагментів і залишає <img> на місці,
//// - замінює оригінальний тег <p> отриманою послідовністю.
//    public void processParagraphPreservePlace(Element p) {
//        // Отримуємо «площину» (flatten) вмісту <p> – список текстових вузлів і <img> у порядку появи.
//        List<Node> flatNodes = flattenNodes(p);
//
//        List<Node> newNodes = new ArrayList<>();
//        StringBuilder currentText = new StringBuilder();
//
//        // Проходимо по кожному вузлу з плоского списку.
//        for (Node node : flatNodes) {
//            if (node instanceof TextNode) {
//                // Накопичуємо текст.
//                currentText.append(((TextNode) node).text());
//            } else if (node instanceof Element el) {
//                if ("img".equals(el.tagName())) {
//                    // Якщо накопичений текст не порожній, створюємо новий <p> з ним.
//                    if (currentText.length() > 0) {
//                        Element newP = new Element(Tag.valueOf("p"), p.baseUri());
//                        newP.addClass("book");
//                        newP.text(currentText.toString());
//                        newNodes.add(newP);
//                        currentText.setLength(0);
//                    }
//                    // Додаємо <img> як окремий вузол.
//                    newNodes.add(el.clone());
//                }
//            }
//        }
//        // Якщо після обходу залишився текст, додаємо його як окремий <p>.
//        if (currentText.length() > 0) {
//            Element newP = new Element(Tag.valueOf("p"), p.baseUri());
//            newP.addClass("book");
//            newP.text(currentText.toString());
//            newNodes.add(newP);
//        }
//
//        // Вставляємо всі сформовані вузли перед оригінальним <p> та видаляємо його.
//        for (Node newNode : newNodes) {
//            p.before(newNode);
//        }
//        p.remove();
//    }
//
//    // Метод, який «розплющує» (flatten) вміст вузла.
//// Він повертає список вузлів, що містять тільки текст (TextNode) або <img>.
//// Для інших елементів рекурсивно обходиться їхній вміст.
//    public List<Node> flattenNodes(Node node) {
//        List<Node> result = new ArrayList<>();
//
//        if (node instanceof TextNode) {
//            String text = ((TextNode) node).text();
//            if (!text.isEmpty()) {
//                System.out.println(node.baseUri());
//                result.add(new TextNode(text));
//            }
//        } else if (node instanceof Element el) {
//            if ("img".equals(el.tagName())) {
//                result.add(el);
//            } else {
//                for (Node child : el.childNodes()) {
//                    result.addAll(flattenNodes(child));
//                }
//            }
//        }
//        return result;
//    }
//}
//
//
//
///*
//*
//* "div > img" : 1
//  "div#block-librusec-abc.block.block-librusec > div.blockinner" : 1
//  "div#content-top > div#block-librusec-abc.block.block-librusec" : 1
//  "div#htmlcontent > div" : 1
//  "div#htmlcontent > div#page_id_target_Section0001.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0002.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0003.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0004.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0005.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0006.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0007.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0008.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0009.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0010.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0011.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0012.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0013.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0014.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0015.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0016.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0017.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0018.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0019.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0020.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0021.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0022.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0023.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0024.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0025.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0026.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0027.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0028.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0029.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0030.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0031.xhtml" : 1
//  "div#htmlcontent > div#page_id_target_Section0032.xhtml" : 1
//  "div#htmlcontent > div.Basic-Text-Frame" : 31
//  "div#main.clear-block > a" : 3
//  "div#main.clear-block > br" : 4
//  "div#main.clear-block > div#content-top" : 1
//  "div#main.clear-block > div#htmlcontent" : 1
//  "div#main.clear-block > div.breadcrumb" : 1
//  "div#main.clear-block > h1.title" : 1
//  "div#main.clear-block > img" : 1
//  "div#main.clear-block > link" : 1
//  "div#main.clear-block > span" : 1
//  "div.Basic-Text-Frame > a#footnote-962279-13-backlink.footnote-link" : 1
//  "div.Basic-Text-Frame > div.footnotes" : 13
//  "div.Basic-Text-Frame > h1#toc_marker-1" : 1
//  "div.Basic-Text-Frame > h1#toc_marker-2" : 1
//  "div.Basic-Text-Frame > h1#toc_marker-3" : 1
//  "div.Basic-Text-Frame > h1#toc_marker-4" : 1
//  "div.Basic-Text-Frame > h1#toc_marker-5" : 1
//  "div.Basic-Text-Frame > h1#toc_marker-6" : 1
//  "div.Basic-Text-Frame > h1#toc_marker-7" : 1
//  "div.Basic-Text-Frame > h1#toc_marker-8" : 1
//  "div.Basic-Text-Frame > h1#toc_marker-9" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-4-1" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-4-2" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-4-3" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-4-4" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-4-5" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-4-6" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-4-7" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-4-8" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-4-9" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-5-1" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-5-2" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-5-3" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-5-4" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-5-5" : 1
//  "div.Basic-Text-Frame > h2#toc_marker-5-6" : 1
//  "div.Basic-Text-Frame > h3" : 98
//  "div.Basic-Text-Frame > h3.para-style-override-10" : 3
//  "div.Basic-Text-Frame > h3.para-style-override-19" : 1
//  "div.Basic-Text-Frame > h4" : 189
//  "div.Basic-Text-Frame > h4.para-style-override-10" : 5
//  "div.Basic-Text-Frame > p" : 1189
//  "div.Basic-Text-Frame > p.BulletDig" : 1095
//  "div.Basic-Text-Frame > p.BulletDig.para-style-override-10" : 83
//  "div.Basic-Text-Frame > p.BulletDig.para-style-override-18" : 48
//  "div.Basic-Text-Frame > p.CENTER" : 815
//  "div.Basic-Text-Frame > p.Citate-sign" : 7
//  "div.Basic-Text-Frame > p.Head4" : 25
//  "div.Basic-Text-Frame > p.Head4.para-style-override-10" : 1
//  "div.Basic-Text-Frame > p.Lit" : 63
//  "div.Basic-Text-Frame > p.Lit.para-style-override-10" : 5
//  "div.Basic-Text-Frame > p.New-page" : 30
//  "div.Basic-Text-Frame > p.No-ParagraphProcessor-Style.para-style-override-15" : 11
//  "div.Basic-Text-Frame > p.No-ParagraphProcessor-Style.para-style-override-20" : 14
//  "div.Basic-Text-Frame > p.No-ParagraphProcessor-Style.para-style-override-21" : 1
//  "div.Basic-Text-Frame > p.No-ParagraphProcessor-Style.para-style-override-22" : 1
//  "div.Basic-Text-Frame > p.insert" : 18
//  "div.Basic-Text-Frame > p.insert.para-style-override-10" : 1
//  "div.Basic-Text-Frame > p.para-style-override-1" : 3
//  "div.Basic-Text-Frame > p.para-style-override-10" : 178
//  "div.Basic-Text-Frame > p.para-style-override-11" : 1
//  "div.Basic-Text-Frame > p.para-style-override-15" : 1
//  "div.Basic-Text-Frame > p.para-style-override-2" : 3
//  "div.Basic-Text-Frame > p.para-style-override-3" : 5
//  "div.Basic-Text-Frame > p.para-style-override-4" : 1
//  "div.Basic-Text-Frame > p.para-style-override-5" : 4
//  "div.Basic-Text-Frame > p.para-style-override-6" : 1
//  "div.Basic-Text-Frame > p.para-style-override-7" : 2
//  "div.Basic-Text-Frame > p.para-style-override-8" : 1
//  "div.Basic-Text-Frame > p.para-style-override-9" : 1
//  "div.Basic-Text-Frame > span.char-style-override-7" : 2
//  "div.Basic-Text-Frame > span.char-style-override-8" : 2
//  "div.blockinner > div.content" : 1
//  "div.breadcrumb > a" : 1
//  "div.content > table" : 1
//  "div.footnote > p.Snoska" : 20
//  "div.footnote > p.Snoska.para-style-override-10" : 3
//  "div.footnotes > div.footnote" : 23
//  "h1#toc_marker-1 > span.FirstLetterInPart" : 1
//  "h1#toc_marker-2 > span.FirstLetterInPart" : 1
//  "h1#toc_marker-3 > span.FirstLetterInPart" : 1
//  "h1#toc_marker-4 > span.FirstLetterInPart" : 1
//  "h1#toc_marker-5 > span.FirstLetterInPart" : 1
//  "h1#toc_marker-6 > span.FirstLetterInPart" : 1
//  "h1#toc_marker-7 > span.FirstLetterInPart" : 1
//  "h1#toc_marker-8 > span.FirstLetterInPart" : 1
//  "h1#toc_marker-9 > span.FirstLetterInPart" : 1
//  "h3 > a#footnote-962279-6-backlink.footnote-link" : 1
//  "h3.para-style-override-10 > span" : 1
//  "h4 > span" : 1
//  "h4 > span.char-style-override-6" : 4
//  "h4 > strong" : 1
//  "p > a#footnote-962279-10-backlink.footnote-link" : 1
//  "p > a#footnote-962279-12-backlink.footnote-link" : 1
//  "p > a#footnote-962279-14-backlink.footnote-link" : 1
//  "p > a#footnote-962279-15-backlink.footnote-link" : 1
//  "p > a#footnote-962279-16-backlink.footnote-link" : 1
//  "p > a#footnote-962279-18-backlink.footnote-link" : 1
//  "p > a#footnote-962279-19-backlink.footnote-link" : 1
//  "p > a#footnote-962279-21-backlink.footnote-link" : 1
//  "p > a#footnote-962279-23-backlink.footnote-link" : 1
//  "p > a#footnote-962279-4-backlink.footnote-link" : 1
//  "p > a#footnote-962279-5-backlink.footnote-link" : 1
//  "p > a#footnote-962279-8-backlink.footnote-link" : 1
//  "p > a#footnote-962279-9-backlink.footnote-link" : 1
//  "p > em" : 57
//  "p > span" : 375
//  "p > span.NoBreak" : 125
//  "p > strong" : 84
//  "p.BulletDig > a#footnote-962279-7-backlink.footnote-link" : 1
//  "p.BulletDig > em" : 8
//  "p.BulletDig > span" : 76
//  "p.BulletDig > span.NoBreak" : 44
//  "p.BulletDig.para-style-override-10 > span" : 33
//  "p.BulletDig.para-style-override-10 > span.NoBreak" : 19
//  "p.BulletDig.para-style-override-18 > span" : 11
//  "p.BulletDig.para-style-override-18 > span.NoBreak" : 4
//  "p.CENTER > span.Basic-Text-Frame" : 4
//  "p.Citate-sign > em" : 7
//  "p.Citate-sign > em.char-style-override-7" : 1
//  "p.Citate-sign > span" : 5
//  "p.Citate-sign > span.char-style-override-5" : 1
//  "p.Citate-sign > span.char-style-override-6" : 4
//  "p.Citate-sign > span.char-style-override-7" : 2
//  "p.Lit > em" : 37
//  "p.Lit > span" : 3
//  "p.Lit > strong" : 11
//  "p.Lit.para-style-override-10 > em" : 5
//  "p.Lit.para-style-override-10 > span" : 11
//  "p.No-ParagraphProcessor-Style.para-style-override-15 > em.char-style-override-11" : 1
//  "p.No-ParagraphProcessor-Style.para-style-override-15 > em.char-style-override-15" : 1
//  "p.No-ParagraphProcessor-Style.para-style-override-15 > span.char-style-override-10" : 1
//  "p.No-ParagraphProcessor-Style.para-style-override-15 > span.char-style-override-11" : 7
//  "p.No-ParagraphProcessor-Style.para-style-override-15 > span.char-style-override-12" : 6
//  "p.No-ParagraphProcessor-Style.para-style-override-15 > span.char-style-override-13" : 1
//  "p.No-ParagraphProcessor-Style.para-style-override-15 > span.char-style-override-15" : 1
//  "p.Snoska > a#footnote-962279-1.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-10.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-13.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-14.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-15.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-16.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-17.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-18.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-19.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-2.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-20.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-22.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-23.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-3.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-4.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-5.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-6.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-7.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-8.footnote-anchor" : 1
//  "p.Snoska > a#footnote-962279-9.footnote-anchor" : 1
//  "p.Snoska > em" : 19
//  "p.Snoska > span" : 1
//  "p.Snoska > span.char-style-override-6" : 20
//  "p.Snoska.para-style-override-10 > a#footnote-962279-11.footnote-anchor" : 1
//  "p.Snoska.para-style-override-10 > a#footnote-962279-12.footnote-anchor" : 1
//  "p.Snoska.para-style-override-10 > a#footnote-962279-21.footnote-anchor" : 1
//  "p.Snoska.para-style-override-10 > em" : 2
//  "p.Snoska.para-style-override-10 > span" : 3
//  "p.Snoska.para-style-override-10 > span.NoBreak" : 2
//  "p.Snoska.para-style-override-10 > span.char-style-override-6" : 2
//  "p.insert > em" : 1
//  "p.insert > span" : 3
//  "p.insert > span.Color-TMP" : 3
//  "p.insert > span.NoBreak" : 2
//  "p.para-style-override-1 > span" : 1
//  "p.para-style-override-10 > a#footnote-962279-22-backlink.footnote-link" : 1
//  "p.para-style-override-10 > a#footnote-962279-3-backlink.footnote-link" : 1
//  "p.para-style-override-10 > em" : 14
//  "p.para-style-override-10 > span" : 214
//  "p.para-style-override-10 > span.NoBreak" : 59
//  "p.para-style-override-10 > strong" : 7
//  "p.para-style-override-11 > span" : 1
//  "p.para-style-override-3 > em.char-style-override-3" : 3
//  "p.para-style-override-3 > span.char-style-override-1" : 3
//  "p.para-style-override-3 > span.char-style-override-2" : 1
//  "p.para-style-override-3 > span.char-style-override-3" : 2
//  "p.para-style-override-7 > span.char-style-override-4" : 5
//  "p.para-style-override-8 > span.char-style-override-4" : 4
//  "span > a#footnote-962279-11-backlink.footnote-link" : 1
//  "span > a#footnote-962279-17-backlink.footnote-link" : 1
//  "span > a#footnote-962279-2-backlink.footnote-link" : 1
//  "span > a#footnote-962279-20-backlink.footnote-link" : 1
//  "span > img.frame-1" : 1
//  "span.Basic-Text-Frame > img.frame-1" : 4
//  "span.char-style-override-5 > a#footnote-962279-1-backlink.footnote-link" : 1
//  "table > tbody" : 1
//  "tbody > tr" : 1
//  "td > a" : 33
//  "tr > td" : 2
//*
//*
//*
//* */