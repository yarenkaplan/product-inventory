package com.yarenkaplan.productinventory.errors;

public class CSVImportException extends RuntimeException {
    public CSVImportException(String header) {
        super("CSV file does not contain a required column for: " + header);
    }
}
