package com.shadoww.parserservice.util.parser.paragraphprocessor.integration;

import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.parser.paragraphprocessor.LibreBookParagraphProcessor;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.Test;

import java.util.List;

//import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
//public class LibreBookParagraphProcessorIntegrationTests {
//
//    private final LibreBookParagraphProcessor paragraphProcessor = new LibreBookParagraphProcessor();
//
//    private final ChapterInstance chapterInstance = new ChapterInstance();
//
//
//    @Test
//    public void shouldProcessParagraphTag() {
//        Element element = new Element("p").text("Paragraph text");
//
//        TextElements result = paragraphProcessor.getParagraph(element, chapterInstance, List.of());
//
//
//        assertNotNull(result);
//        assertSame(1, result.size());
////        System.out.println(result.first());
////        System.out.println(result.first().attr("text"));
//        assertEquals("Paragraph text", result.first().attr("text"));
//
//    }
//
//    @Test
//    public void shouldProcessParagraphWithChild() {
//        Element child = new Element("i").text("i tag");
//        Element element = new Element("p").appendChild(child);
//
//        TextElements result = paragraphProcessor.getParagraph(element, chapterInstance, List.of());
//
//
//        assertNotNull(result);
//        assertSame(1, result.size());
////        System.out.println(result.first());
////        System.out.println(result.first().attr("text"));
//        assertEquals(child.outerHtml(), result.first().attr("text"));
//    }
//
//
//}
