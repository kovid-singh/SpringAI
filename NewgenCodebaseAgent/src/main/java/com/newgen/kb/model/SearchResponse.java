package com.newgen.kb.model;
import java.util.List;
public record SearchResponse(String shortAnswerDraft, List<SearchMatch> matches) { }
