package com.shadoww.parserservice.util.formatters;

import com.shadoww.parserservice.util.instances.ChapterInstance;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ChapterFormatter {
    public static List<ChapterInstance> formatChapters(List<ChapterInstance> chapters) {
        List<ChapterInstance> formattedChapters = new ArrayList<>();
        for (var current : chapters) {
            if (current == null || current.isEmpty()) {
                continue;
            }
            if (formattedChapters.isEmpty() && current.isTitleEmpty()) {
                current.addTitle("* * *");
                formattedChapters.add(current);
            } else if (current.isTitleEmpty()) {
                ChapterInstance prev = formattedChapters.isEmpty() ? new ChapterInstance() : formattedChapters.remove(formattedChapters.size() - 1);
                prev.addChapterInstance(current);
                formattedChapters.add(prev);
            } else if (!current.isTextEmpty() && !current.getTextElements().getElements().stream().allMatch(e -> e.attributes().isEmpty())) {
                formattedChapters.add(current);
            }
        }
        return formattedChapters;
    }

    public static List<ChapterInstance> addChapterNumber(List<ChapterInstance> chapters) {
        List<ChapterInstance> numberedChapters = new ArrayList<>(chapters);
        for (int i = 0; i < numberedChapters.size(); i++) {
            numberedChapters.get(i).setChapterNumber(i + 1);
        }
        return numberedChapters;
    }



//    public Deque<ChapterInstance> formatChapters(List<ChapterInstance> chapters) {
//        Deque<ChapterInstance> formattedChapters = new ArrayDeque<>();
//
//        for (var current : chapters) {
//            if (current == null || current.isEmpty()) {
//                continue;
//            }
//
//            // Якщо це перший розділ і він без заголовка — додати декоративний заголовок
//            if (formattedChapters.isEmpty() && current.isTitleEmpty()) {
//
//                current.addTitle("* * *");
//                formattedChapters.addLast(current);
//            }
//
//            // Якщо немає заголовка — приєднати до попереднього розділу
//            else if (current.isTitleEmpty()) {
//                ChapterInstance prev = formattedChapters.pollFirst();
//
//                if(prev == null) {
//                    prev = new ChapterInstance();
//                }
//
//                prev.addChapterInstance(current);
//                formattedChapters.addLast(prev);
//            }
//            // Якщо немає тексту або він без атрибутів — ігноруємо
//            else if (current.isTextEmpty() || current.getTextElements().stream().allMatch(e -> e.attributes().isEmpty())) {
//                continue;
////                    ChapterInstance prev = !stack.isEmpty() ? stack.pop() : new ChapterInstance();
////                    prev.addTextElement(TextFormatter.parseToPattern(new Element("b").text(current.getTitle()), ElementType.Other));
////                    stack.push(prev);
//            }
//
//            formattedChapters.addLast(current);
//        }
//
//        return formattedChapters;
//    }
//
//
//    private List<ChapterInstance> addChapterNumber(Deque<ChapterInstance> chapters) {
//        AtomicInteger number = new AtomicInteger(1);
//
//        chapters.forEach(c->c.setChapterNumber(number.getAndIncrement()));
//
//        return new ArrayList<>(chapters);
//    }
}
