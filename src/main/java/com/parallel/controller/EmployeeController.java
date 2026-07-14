package com.parallel.controller;

import com.parallel.dto.CombinedEmployeeDetails;
import com.parallel.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    
    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);
    private final EmployeeService employeeService;
    
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }
    
    @GetMapping("/{employeeId}")
    public CompletableFuture<ResponseEntity<CombinedEmployeeDetails>> getEmployeeDetails(
            @PathVariable String employeeId,
            @RequestParam(required = false, defaultValue = "15000") Long timeoutMs) {
        
        logger.info("Received request for employeeId: {} with timeout: {} ms", employeeId, timeoutMs);
        
        return employeeService.getCombinedEmployeeDetailsWithTimeout(employeeId, timeoutMs)
                .thenApply(ResponseEntity::ok)
                .exceptionally(ex -> {
                    logger.error("Error processing request for employeeId: {}", employeeId, ex);
                    CombinedEmployeeDetails errorResponse = new CombinedEmployeeDetails();
                    errorResponse.setEmployeeId(employeeId);
                    errorResponse.setStatus("ERROR");
                    errorResponse.setMessage("Internal server error: " + ex.getMessage());
                    return ResponseEntity.internalServerError().body(errorResponse);
                });
    }
    
    @GetMapping("/{employeeId}/sync")
    public ResponseEntity<CombinedEmployeeDetails> getEmployeeDetailsSync(
            @PathVariable String employeeId) {
        
        logger.info("Received sync request for employeeId: {}", employeeId);
        
        try {
            CombinedEmployeeDetails result = employeeService.getCombinedEmployeeDetails(employeeId).get();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error processing sync request for employeeId: {}", employeeId, e);
            CombinedEmployeeDetails errorResponse = new CombinedEmployeeDetails();
            errorResponse.setEmployeeId(employeeId);
            errorResponse.setStatus("ERROR");
            errorResponse.setMessage("Internal server error: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}
