package com.shadoww.parserservice.util.parser.elementsformatter;

import com.shadoww.api.util.texformatters.types.ElementType;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class AncientRomeElementsFormatter implements ElementsFormatter {
    @Override
    public Elements format(Elements elements) {

        Elements newElements = new Elements();

        for (var element : elements) {

            StringBuilder aggregatedText = new StringBuilder();

            String tagName = element.tagName();

            if (!tagName.equals("div")) {
                newElements.add(element);

                continue;
            }


            // Якщо елемент є контейнером, обробити його дочірні елементи
            for (var node : element.childNodes()) {
                if (node instanceof org.jsoup.nodes.Element childElement) {
                    tagName = childElement.tagName();

//                    System.out.println(node);
                    if (tagName.equals("p")) {
                        // Додати накопичений текст як новий параграф перед обробкою <p>

                        if (!aggregatedText.toString().trim().isEmpty()) {

                            Element p = new Element("p").text(aggregatedText.toString().trim());

                            System.out.println(p);
                            newElements.add(p);

                            aggregatedText.setLength(0);
                        }
//                             Обробити <p>
                        if (!childElement.ownText().isEmpty()) {
                            System.out.println("Text p: " + childElement);
                            newElements.add(childElement.text(childElement.text().trim()));
                        }
                    } else {
                        // Збирати текст із дочірніх елементів, які не є <p>
                        aggregatedText.append(childElement.text());
                    }
                } else if (node instanceof org.jsoup.nodes.TextNode textNode) {
                    // Додати текст із текстових вузлів
                    aggregatedText.append(textNode.text());
                }
            }


            // Додати зібраний текст, якщо залишився після обробки
            if (aggregatedText.length() > 0) {
                newElements.add(new Element("p").text(aggregatedText.toString().trim()));
            }
        }


        return newElements;
    }
}
