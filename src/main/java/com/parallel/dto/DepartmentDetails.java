package com.parallel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentDetails {
    private String employeeId;
    private String department;
    private String designation;
    private String manager;
    @JsonProperty("teamSize")
    private Integer teamSize;
    private String location;
}
