package com.newgen.kb.cli;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.newgen.kb.service.IndexService;
import com.newgen.kb.service.SearchService;
import java.util.Arrays;
import org.springframework.stereotype.Component;

@Component
public class KbCli {
  private final IndexService index; private final SearchService search; private final ObjectMapper mapper;
  public KbCli(IndexService index,SearchService search,ObjectMapper mapper){this.index=index;this.search=search;this.mapper=mapper;}
  public void run(String[] args) throws Exception {
    String command=args[0].toLowerCase();
    if("build".equals(command)){System.err.println("Built local index with "+index.build()+" records."); return;}
    if("search".equals(command)){
      if(args.length<2) throw new IllegalArgumentException("Usage: search \"issue text\" [--top-k N] [--json]");
      String query=args[1]; int topK=5; boolean json=Arrays.asList(args).contains("--json");
      for(int i=2;i<args.length-1;i++) if("--top-k".equals(args[i])) topK=Integer.parseInt(args[i+1]);
      var result=search.search(query,topK);
      if(json) System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(result));
      else {System.out.println(result.shortAnswerDraft()); result.matches().forEach(m->System.out.printf("%.4f | %s | %s | row %d%n%s%n%n",m.similarityScore(),m.record().sourceFile(),m.record().sourceSheet(),m.record().sourceRow(),m.record().issue()));}
      return;
    }
    throw new IllegalArgumentException("Supported commands: build, search");
  }
}
