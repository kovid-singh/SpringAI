package com.newgen.kb.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.newgen.kb.config.KbProperties;
import com.newgen.kb.model.KbRecord;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class IndexService {
  private final ExcelIngestionService ingestion; private final KbProperties properties; private final ObjectMapper mapper;
  public IndexService(ExcelIngestionService ingestion,KbProperties properties,ObjectMapper mapper){this.ingestion=ingestion;this.properties=properties;this.mapper=mapper;}
  public int build() throws Exception {
    List<KbRecord> records=ingestion.readAll(properties.knowledgePath()); Path dir=properties.indexPath(); Files.createDirectories(dir);
    try(var writer=Files.newBufferedWriter(dir.resolve("records.jsonl"),StandardCharsets.UTF_8)) { for(KbRecord r:records){writer.write(mapper.writeValueAsString(r));writer.newLine();} }
    Map<String,Object> index=buildIndex(records); mapper.writerWithDefaultPrettyPrinter().writeValue(dir.resolve("search_index.json").toFile(),index);
    Map<String,Object> manifest=Map.of("recordCount",records.size(),"createdAt",Instant.now().toString(),"format","tf-idf-cosine-v1"); mapper.writerWithDefaultPrettyPrinter().writeValue(dir.resolve("manifest.json").toFile(),manifest);
    return records.size();
  }
  private Map<String,Object> buildIndex(List<KbRecord> records){ Map<String,Integer> df=new TreeMap<>(); for(KbRecord r:records){Set<String> seen=new HashSet<>(tokens(text(r)));seen.forEach(t->df.merge(t,1,Integer::sum));} return Map.of("documentCount",records.size(),"documentFrequency",df); }
  public List<KbRecord> loadRecords() throws Exception { Path f=properties.indexPath().resolve("records.jsonl"); if(!Files.exists(f)) return List.of(); List<KbRecord> out=new ArrayList<>(); for(String line:Files.readAllLines(f)){if(!line.isBlank())out.add(mapper.readValue(line,KbRecord.class));} return out; }
  public Map<String,Integer> loadDf() throws Exception {Path f=properties.indexPath().resolve("search_index.json");if(!Files.exists(f))return Map.of();Map<String,Object> root=mapper.readValue(f.toFile(),new TypeReference<>(){});Object v=root.get("documentFrequency");return mapper.convertValue(v,new TypeReference<Map<String,Integer>>(){});}
  public static String text(KbRecord r){return String.join(" ",r.issue(),r.resolution(),r.status(),r.category(),r.ticket(),r.cqrn());}
  public static List<String> tokens(String v){return Arrays.stream(v.toLowerCase().split("[^a-z0-9]+" )).filter(x->x.length()>1).toList();}
}
