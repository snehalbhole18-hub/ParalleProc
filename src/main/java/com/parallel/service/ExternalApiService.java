package com.parallel.service;

import com.parallel.dto.DepartmentDetails;
import com.parallel.dto.FinancialDetails;
import com.parallel.dto.PersonalDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
public class ExternalApiService {
    
    private final WebClient webClient;
    
    public ExternalApiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("http://localhost:8081")
                .build();
    }
    
    public Mono<PersonalDetails> getPersonalDetails(String employeeId) {
        return webClient.get()
                .uri("/api/personal/{employeeId}", employeeId)
                .retrieve()
                .bodyToMono(PersonalDetails.class)
                .timeout(Duration.ofSeconds(5))
                .onErrorResume(WebClientResponseException.NotFound.class, e -> {
                    PersonalDetails fallback = new PersonalDetails();
                    fallback.setEmployeeId(employeeId);
                    fallback.setFirstName("Unknown");
                    fallback.setLastName("Unknown");
                    fallback.setEmail("unknown@example.com");
                    fallback.setPhoneNumber("N/A");
                    fallback.setDateOfBirth("N/A");
                    fallback.setAddress("N/A");
                    return Mono.just(fallback);
                })
                .onErrorResume(e -> {
                    PersonalDetails fallback = new PersonalDetails();
                    fallback.setEmployeeId(employeeId);
                    fallback.setFirstName("Error");
                    fallback.setLastName("Error");
                    fallback.setEmail("error@example.com");
                    fallback.setPhoneNumber("N/A");
                    fallback.setDateOfBirth("N/A");
                    fallback.setAddress("N/A");
                    return Mono.just(fallback);
                });
    }
    
    public Mono<FinancialDetails> getFinancialDetails(String employeeId) {
        return webClient.get()
                .uri("/api/financial/{employeeId}", employeeId)
                .retrieve()
                .bodyToMono(FinancialDetails.class)
                .timeout(Duration.ofSeconds(5))
                .onErrorResume(WebClientResponseException.NotFound.class, e -> {
                    FinancialDetails fallback = new FinancialDetails();
                    fallback.setEmployeeId(employeeId);
                    fallback.setSalary("0");
                    fallback.setCurrency("USD");
                    fallback.setBankAccount("N/A");
                    fallback.setTaxId("N/A");
                    fallback.setJoiningDate("N/A");
                    fallback.setGrade("N/A");
                    return Mono.just(fallback);
                })
                .onErrorResume(e -> {
                    FinancialDetails fallback = new FinancialDetails();
                    fallback.setEmployeeId(employeeId);
                    fallback.setSalary("0");
                    fallback.setCurrency("USD");
                    fallback.setBankAccount("N/A");
                    fallback.setTaxId("N/A");
                    fallback.setJoiningDate("N/A");
                    fallback.setGrade("N/A");
                    return Mono.just(fallback);
                });
    }
    
    public Mono<DepartmentDetails> getDepartmentDetails(String employeeId) {
        return webClient.get()
                .uri("/api/department/{employeeId}", employeeId)
                .retrieve()
                .bodyToMono(DepartmentDetails.class)
                .timeout(Duration.ofSeconds(5))
                .onErrorResume(WebClientResponseException.NotFound.class, e -> {
                    DepartmentDetails fallback = new DepartmentDetails();
                    fallback.setEmployeeId(employeeId);
                    fallback.setDepartment("Unknown");
                    fallback.setDesignation("Unknown");
                    fallback.setManager("Unknown");
                    fallback.setTeamSize(0);
                    fallback.setLocation("Unknown");
                    return Mono.just(fallback);
                })
                .onErrorResume(e -> {
                    DepartmentDetails fallback = new DepartmentDetails();
                    fallback.setEmployeeId(employeeId);
                    fallback.setDepartment("Error");
                    fallback.setDesignation("Error");
                    fallback.setManager("Unknown");
                    fallback.setTeamSize(0);
                    fallback.setLocation("Unknown");
                    return Mono.just(fallback);
                });
    }
}
