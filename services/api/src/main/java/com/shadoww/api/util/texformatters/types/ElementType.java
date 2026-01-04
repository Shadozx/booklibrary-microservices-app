package com.shadoww.api.util.texformatters.types;


/**
 * Типи елементів тексту
 */
public enum ElementType {
    Paragraph,  // Звичайний параграф (<p>)
    Quote,      // Цитата в кілька рядків (<blockquote>)
    Image,      // Зображення (<img>)
    //    Heading,    // Заголовок (<h1>–<h6>, <title> у FB2)
//    List,       // Список (<ul>, <ol>)
    Text,       // Звичайний текстовий фрагмент
    Styled,     // Вкладений стилізований текст (<i>, <b>, <u>, <s> тощо)
    Other       // Некласифікований елемент (<div>)
}
