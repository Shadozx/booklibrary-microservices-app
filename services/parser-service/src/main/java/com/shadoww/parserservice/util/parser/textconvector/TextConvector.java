package com.shadoww.parserservice.util.parser.textconvector;

import com.shadoww.parserservice.util.instances.ChapterInstance;
import org.jsoup.nodes.Element;

import java.util.Deque;
import java.util.List;
import java.util.Stack;

public interface TextConvector {

    void transform(Deque<ChapterInstance> chapterInstances, Element el);
}
