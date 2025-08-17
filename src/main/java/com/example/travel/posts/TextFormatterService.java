package com.example.travel.posts;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TextFormatterService {

    public int countWords(String sentence) {
        if (sentence == null || sentence.isEmpty()) {
            return 0;
        }
        return sentence.split("\\s+").length;
    }

    public List<String> splitIntoSentences(String paragraph) {
        if (paragraph == null || paragraph.isEmpty()) {
            return Collections.emptyList();
        }
        String regex = "(?<!\\w\\.\\w.)(?<![A-Z][a-z]\\.)(?<![0-9]\\.)(?<=\\.|\\?)\\s";
        String[] sentences = paragraph.split(regex);
        return Arrays.asList(sentences);
    }

    public String wrapWithTagWithoutSplitting(String text, String tag) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return String.format("%s%s%s", tag, text, tag.equals("<p>") ? "</p>" : "");
    }

    public String wrapWithTag(String text, String tag) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        List<String> sentences = splitIntoSentences(text);
        String tagClose = tag.equals("<p>") ? "</p>" : "";
        return sentences.stream()
                .map(sentence -> String.format("%s%s%s", tag, sentence, tagClose))
                .collect(Collectors.joining());
    }

    public Map<String, Integer> mergeSentences(Map<String, Integer> sentenceDict) {
        List<String> keys = new ArrayList<>(sentenceDict.keySet());
        List<String> mergedSentences = new ArrayList<>();
        Map<String, Integer> mergedDict = new LinkedHashMap<>();

        int i = 0;
        while (i < keys.size()) {
            String sentence = keys.get(i);
            int wordCount = sentenceDict.get(sentence);
            if (wordCount <= 15 && i < keys.size() - 1) {
                String nextSentence = keys.get(i + 1);
                int nextWordCount = sentenceDict.get(nextSentence);
                if (nextWordCount <= 15) {
                    String merged = sentence + " " + nextSentence;
                    mergedSentences.add(merged);
                    mergedDict.put(merged, wordCount + nextWordCount);
                    i += 2;
                } else {
                    mergedSentences.add(sentence);
                    mergedDict.put(sentence, wordCount);
                    i++;
                }
            } else {
                mergedSentences.add(sentence);
                mergedDict.put(sentence, wordCount);
                i++;
            }
        }
        return mergedDict;
    }

    public String paragraphFormatter(String paragraph) {
        if (paragraph == null || paragraph.isEmpty()) {
            return paragraph;
        }
        List<String> sentences = splitIntoSentences(paragraph);
        Map<String, Integer> sentenceDict = sentences.stream()
                .collect(Collectors.toMap(sentence -> sentence, this::countWords));
        Map<String, Integer> mergedDict = mergeSentences(sentenceDict);
        List<String> mergedSentences = new ArrayList<>(mergedDict.keySet());
        mergedSentences.replaceAll(String::trim);
        return String.join(" <br><br>", mergedSentences);
    }
}