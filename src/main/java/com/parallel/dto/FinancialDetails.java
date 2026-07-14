package com.parallel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinancialDetails {
    private String employeeId;
    private String salary;
    private String currency;
    @JsonProperty("bankAccount")
    private String bankAccount;
    @JsonProperty("taxId")
    private String taxId;
    @JsonProperty("joiningDate")
    private String joiningDate;
    private String grade;
}
