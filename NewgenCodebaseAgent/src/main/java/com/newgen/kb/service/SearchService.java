package com.newgen.kb.service;

import com.newgen.kb.model.*;

import java.util.*;

import org.springframework.stereotype.Service;

@Service
public class SearchService {
    private final IndexService index;

    public SearchService(IndexService index) {
        this.index = index;
    }

    public SearchResponse search(String query, int topK) throws Exception {
        if (query == null || query.trim().isBlank())
            return new SearchResponse("No reliable historical match was found.", List.of());
        List<KbRecord> records = index.loadRecords();
        Map<String, Integer> df = index.loadDf();
        if (records.isEmpty() || df.isEmpty())
            return new SearchResponse("No reliable historical match was found. Build the local index first.", List.of());
        Map<String, Double> q = vector(IndexService.tokens(query), df, records.size());
        List<SearchMatch> matches = new ArrayList<>();
        for (KbRecord r : records) {
            double score = cosine(q, vector(IndexService.tokens(IndexService.text(r)), df, records.size()));
            if (score > 0) matches.add(new SearchMatch(round(score), r));
        }
        matches.sort(Comparator.comparingDouble(SearchMatch::similarityScore).reversed());
        matches = matches.stream().limit(Math.max(1, Math.min(topK, 20))).toList();
        if (matches.isEmpty() || matches.getFirst().similarityScore() < 0.10)
            return new SearchResponse("No reliable historical match was found.", List.of());
        SearchMatch best = matches.getFirst();
        String certainty = best.similarityScore() < 0.22 ? "Match is uncertain. " : "";
        return new SearchResponse(certainty + "Closest historical resolution: " + (best.record().resolution().isBlank() ? "No resolution text available." : best.record().resolution()), matches);
    }

    private Map<String, Double> vector(List<String> tokens, Map<String, Integer> df, int n) {
        Map<String, Integer> tf = new HashMap<>();
        tokens.forEach(t -> tf.merge(t, 1, Integer::sum));
        Map<String, Double> out = new HashMap<>();
        for (var e : tf.entrySet()) {
            int d = df.getOrDefault(e.getKey(), 0);
            if (d > 0) out.put(e.getKey(), (1 + Math.log(e.getValue())) * Math.log((n + 1.0) / (d + 1.0)));
        }
        return out;
    }

    private double cosine(Map<String, Double> a, Map<String, Double> b) {
        double dot = 0, aa = 0, bb = 0;
        for (double x : a.values()) aa += x * x;
        for (double y : b.values()) bb += y * y;
        for (var e : a.entrySet()) dot += e.getValue() * b.getOrDefault(e.getKey(), 0.0);
        return aa == 0 || bb == 0 ? 0 : dot / Math.sqrt(aa * bb);
    }

    private double round(double d) {
        return Math.round(d * 10000.0) / 10000.0;
    }
}
