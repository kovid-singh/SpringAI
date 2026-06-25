package com.newgen.kb.model;

public record KbRecord(String issue, String resolution, String status, String ticket, String cqrn,
                       String category, String raisedDate, String resolvedDate,
                       String sourceFile, String sourceSheet, int sourceRow) { }
