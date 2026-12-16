package com.yarenkaplan.productinventory.dto.errors;

import com.yarenkaplan.productinventory.enums.ImportSeverity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ProductImportIssueDTO {
    private Long recordNumber;
    private String fieldName;
    private String message;
    private ImportSeverity importSeverity;
}
