package com.parallel.service;

import com.parallel.dto.CombinedEmployeeDetails;
import com.parallel.dto.DepartmentDetails;
import com.parallel.dto.FinancialDetails;
import com.parallel.dto.PersonalDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Service
public class EmployeeService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);
    private final ExternalApiService externalApiService;
    private final Executor executor = Executors.newFixedThreadPool(10);
    
    public EmployeeService(ExternalApiService externalApiService) {
        this.externalApiService = externalApiService;
    }
    
    public CompletableFuture<CombinedEmployeeDetails> getCombinedEmployeeDetails(String employeeId) {
        Instant startTime = Instant.now();
        logger.info("Fetching combined employee details for employeeId: {}", employeeId);
        
        CompletableFuture<PersonalDetails> personalFuture = externalApiService.getPersonalDetails(employeeId)
                .toFuture();
        
        CompletableFuture<FinancialDetails> financialFuture = externalApiService.getFinancialDetails(employeeId)
                .toFuture();
        
        CompletableFuture<DepartmentDetails> departmentFuture = externalApiService.getDepartmentDetails(employeeId)
                .toFuture();
        
        return CompletableFuture.allOf(personalFuture, financialFuture, departmentFuture)
                .thenApplyAsync(v -> {
                    try {
                        PersonalDetails personal = personalFuture.get();
                        FinancialDetails financial = financialFuture.get();
                        DepartmentDetails department = departmentFuture.get();
                        
                        CombinedEmployeeDetails combined = new CombinedEmployeeDetails();
                        combined.setEmployeeId(employeeId);
                        combined.setPersonalDetails(personal);
                        combined.setFinancialDetails(financial);
                        combined.setDepartmentDetails(department);
                        combined.setStatus("SUCCESS");
                        combined.setMessage("Employee details fetched successfully");
                        
                        Instant endTime = Instant.now();
                        long duration = Duration.between(startTime, endTime).toMillis();
                        logger.info("Successfully fetched combined employee details for employeeId: {} in {} ms", 
                                employeeId, duration);
                        
                        return combined;
                    } catch (Exception e) {
                        logger.error("Error combining employee details for employeeId: {}", employeeId, e);
                        
                        CombinedEmployeeDetails errorResponse = new CombinedEmployeeDetails();
                        errorResponse.setEmployeeId(employeeId);
                        errorResponse.setStatus("ERROR");
                        errorResponse.setMessage("Error combining employee details: " + e.getMessage());
                        
                        return errorResponse;
                    }
                }, executor)
                .exceptionally(ex -> {
                    logger.error("Exception fetching combined employee details for employeeId: {}", employeeId, ex);
                    
                    CombinedEmployeeDetails errorResponse = new CombinedEmployeeDetails();
                    errorResponse.setEmployeeId(employeeId);
                    errorResponse.setStatus("ERROR");
                    errorResponse.setMessage("Exception: " + ex.getMessage());
                    
                    Instant endTime = Instant.now();
                    long duration = Duration.between(startTime, endTime).toMillis();
                    logger.info("Failed to fetch combined employee details for employeeId: {} in {} ms", 
                            employeeId, duration);
                    
                    return errorResponse;
                });
    }
    
    public CompletableFuture<CombinedEmployeeDetails> getCombinedEmployeeDetailsWithTimeout(String employeeId, long timeoutMs) {
        return getCombinedEmployeeDetails(employeeId)
                .orTimeout(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)
                .exceptionally(ex -> {
                    if (ex instanceof java.util.concurrent.TimeoutException) {
                        logger.warn("Timeout fetching combined employee details for employeeId: {}", employeeId);
                        CombinedEmployeeDetails timeoutResponse = new CombinedEmployeeDetails();
                        timeoutResponse.setEmployeeId(employeeId);
                        timeoutResponse.setStatus("TIMEOUT");
                        timeoutResponse.setMessage("Request timed out after " + timeoutMs + " ms");
                        return timeoutResponse;
                    }
                    return getCombinedEmployeeDetails(employeeId).join();
                });
    }
}
