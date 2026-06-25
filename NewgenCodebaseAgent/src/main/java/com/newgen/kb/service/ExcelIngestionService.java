package com.newgen.kb.service;

import com.newgen.kb.model.KbRecord;
import java.io.InputStream;
import java.nio.file.*;
import java.util.*;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;

@Service
public class ExcelIngestionService {
  private final SecretRedactor redactor;
  private static final Map<String,List<String>> HEADERS = Map.of(
    "issue", List.of("description","issue","issue description","problem"),
    "resolution", List.of("newgen comments","product comments","remarks","solution","resolution","fix"),
    "status", List.of("status","dev uat status"),
    "ticket", List.of("ticket","ticket no","ticket number"),
    "cqrn", List.of("cqrn","cqr","cqr no","cqr number"),
    "category", List.of("category"), "raisedDate", List.of("raised date","created date"),
    "resolvedDate", List.of("resolved date","closed date")
  );
  public ExcelIngestionService(SecretRedactor redactor) { this.redactor = redactor; }
  public List<KbRecord> readAll(Path knowledgeDir) throws Exception {
    if (!Files.isDirectory(knowledgeDir)) return List.of();
    List<KbRecord> records = new ArrayList<>();
    try (var files = Files.list(knowledgeDir)) {
      for (Path file : files.filter(this::excelFile).sorted().toList()) records.addAll(readWorkbook(file));
    }
    return records;
  }
  private boolean excelFile(Path p) { String n=p.getFileName().toString().toLowerCase(); return n.endsWith(".xlsx") || n.endsWith(".xlsm"); }
  private List<KbRecord> readWorkbook(Path file) throws Exception {
    List<KbRecord> out = new ArrayList<>(); DataFormatter fmt = new DataFormatter();
    try (InputStream in=Files.newInputStream(file); Workbook wb=WorkbookFactory.create(in)) {
      for (Sheet sheet: wb) {
        if (sheet.getPhysicalNumberOfRows()==0) continue;
        Row header=sheet.getRow(sheet.getFirstRowNum()); if(header==null) continue;
        Map<String,Integer> columns = detectColumns(header, fmt);
        Integer issueCol=columns.get("issue"); if(issueCol==null) continue;
        for(int r=header.getRowNum()+1;r<=sheet.getLastRowNum();r++) {
          Row row=sheet.getRow(r); if(row==null) continue;
          String issue=cell(row, issueCol, fmt); if(issue.trim().length()<4) continue;
          out.add(new KbRecord(redactor.redact(issue), redactor.redact(field(row,columns,"resolution",fmt)), redactor.redact(field(row,columns,"status",fmt)),
            redactor.redact(field(row,columns,"ticket",fmt)), redactor.redact(field(row,columns,"cqrn",fmt)), redactor.redact(field(row,columns,"category",fmt)),
            redactor.redact(field(row,columns,"raisedDate",fmt)), redactor.redact(field(row,columns,"resolvedDate",fmt)), file.getFileName().toString(), sheet.getSheetName(), r+1));
        }
      }
    }
    return out;
  }
  private Map<String,Integer> detectColumns(Row header, DataFormatter fmt) {
    Map<String,Integer> found=new HashMap<>();
    for(Cell c: header) { String h=norm(fmt.formatCellValue(c)); for(var e:HEADERS.entrySet()) if(e.getValue().contains(h)) found.putIfAbsent(e.getKey(), c.getColumnIndex()); }
    return found;
  }
  private String field(Row row,Map<String,Integer> c,String key,DataFormatter f){return c.containsKey(key)?cell(row,c.get(key),f):"";}
  private String cell(Row row,int index,DataFormatter f){Cell c=row.getCell(index,Row.MissingCellPolicy.RETURN_BLANK_AS_NULL); return c==null?"":f.formatCellValue(c).trim();}
  private String norm(String s){return s==null?"":s.trim().toLowerCase().replaceAll("\\s+"," ");}
}
