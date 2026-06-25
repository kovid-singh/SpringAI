package com.newgen.kb.tool;

import com.newgen.kb.model.SearchResponse;
import com.newgen.kb.service.SearchService;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class NewgenKbTools {
    private final SearchService search;

    public NewgenKbTools(SearchService search) {
        this.search = search;
    }

    @McpTool(
        name = "search_newgen_kb",
        description = "Search local historical Newgen issue records. Return citations with source file, worksheet and row. Do not use information not returned by this tool."
    )
    public SearchResponse searchNewgenKb(
            @McpToolParam(description = "Newgen issue description or symptoms", required = true) String issueDescription,
            @McpToolParam(description = "Maximum results, 1 to 20; default 5", required = false) Integer topK) throws Exception {
        return search.search(issueDescription, topK == null ? 5 : topK);
    }
}
