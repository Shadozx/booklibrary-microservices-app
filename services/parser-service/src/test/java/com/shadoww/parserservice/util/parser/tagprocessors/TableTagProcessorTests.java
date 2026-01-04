package com.shadoww.parserservice.util.parser.tagprocessors;

//import com.shadoww.api.util.texformatters.elements.TextElement;
//import com.shadoww.api.util.texformatters.elements.TextElements;
//import com.shadoww.api.util.texformatters.types.ElementType;
//import com.shadoww.parserservice.util.instances.ChapterInstance;
//import com.shadoww.parserservice.util.instances.ImageInstance;
//import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
//import org.jsoup.nodes.Element;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//import java.util.function.Predicate;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.*;
//
//public class TableTagProcessorTests {
//
//    private TextFormatterProvider mockFormatter;
//    private TableTagProcessor processor;
//
//    @BeforeEach
//    public void setUp() {
//        mockFormatter = mock(TextFormatterProvider.class);
//        processor = new TableTagProcessor(mockFormatter);
//
//        when(mockFormatter.formatText(any(), eq(ElementType.Paragraph)))
//                .thenAnswer(invocation -> {
//                    Element el = invocation.getArgument(0);
//                    System.out.println(el);
//                    System.out.println(el.toString());
//                    return new TextElement(ElementType.Paragraph, Map.of("text", el.text()));
//                });
//    }
//
//    // --- SUPPORTS ---
//
//    @Test
//    public void shouldSupportTableTagUsingDefaultConstructor() {
//        Element table = new Element("table");
//        Element div = new Element("div");
//
//        assertTrue(processor.supports(table));
//        assertFalse(processor.supports(div));
//    }
//
//    @Test
//    public void shouldRespectCustomPredicateInConstructor() {
//        Predicate<Element> onlyDiv = el -> "div".equals(el.tagName());
//        TableTagProcessor customProcessor = new TableTagProcessor(mockFormatter, onlyDiv);
//
//        assertTrue(customProcessor.supports(new Element("div")));
//        assertFalse(customProcessor.supports(new Element("table")));
//    }
//
//    // --- PROCESS ---
//
//    @Test
//    public void shouldProcessDirectTextInsideTable() {
//        Element table = new Element("table").text("Direct text");
//        ChapterInstance chapter = new ChapterInstance();
//        List<ImageInstance> images = new ArrayList<>();
//
//        TextElements result = processor.process(table, chapter, images);
//
//        assertNotNull(result);
//        assertFalse(result.isEmpty());
//        assertEquals(1, result.size());
//        assertEquals("Direct text", result.first().attr("text"));
//        verify(mockFormatter).formatText(any(Element.class), eq(ElementType.Paragraph));
//    }
//
//    @Test
//    public void shouldProcessTdElementsInTable() {
//        Element table = new Element("table");
//        Element tr = new Element("tr");
//        Element td = new Element("td").text("cell");
//        tr.appendChild(td);
//        table.appendChild(tr);
//
//        ChapterInstance chapter = new ChapterInstance();
//        List<ImageInstance> images = new ArrayList<>();
//
//
//        TextElements result = processor.process(table, chapter, images);
//
//        assertFalse(result.isEmpty());
//        assertEquals("cell", result.first().attr("text"));
//        verify(mockFormatter, times(1)).formatText(any(Element.class), eq(ElementType.Paragraph));
//        assertNotNull(result);
//    }
//
//    @Test
//    public void shouldProcessDirectTextAndTdElementsTogether() {
//        Element table = new Element("table").text("Table intro text");
//        Element tr = new Element("tr");
//        Element td = new Element("td").text("cell");
//        tr.appendChild(td);
//        table.appendChild(tr);
//
//        ChapterInstance chapter = new ChapterInstance();
//        List<ImageInstance> images = new ArrayList<>();
//
//        TextElements result = processor.process(table, chapter, images);
//
//        assertFalse(result.isEmpty());
//        assertEquals(2, result.size());
//        assertEquals("Table intro text", result.first().attr("text"));
//        assertEquals("cell", result.get(1).attr("text"));
//        // Має викликатись 2 рази: 1 за текст, 1 за td
//        verify(mockFormatter, times(2)).formatText(any(Element.class), eq(ElementType.Paragraph));
//        assertNotNull(result);
//    }
//
//    @Test
//    public void shouldReturnEmptyTextElementsWhenTableIsEmpty() {
//        Element table = new Element("table");
//        ChapterInstance chapter = new ChapterInstance();
//        List<ImageInstance> images = new ArrayList<>();
//
//        TextElements result = processor.process(table, chapter, images);
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        // Жодного виклику форматтера
//        verify(mockFormatter, never()).formatText(any(), any());
//    }
//}
