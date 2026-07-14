package com.parallel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CombinedEmployeeDetails {
    private String employeeId;
    private PersonalDetails personalDetails;
    private FinancialDetails financialDetails;
    private DepartmentDetails departmentDetails;
    private String status;
    private String message;
}
