package com.reliaquest.api.service;

import com.reliaquest.api.exception.EmployeeApiException;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private static final String BASE_URL = "http://localhost:8112/api/v1/employee";
    private final RestTemplate restTemplate = new RestTemplate();

    public List<Employee> getAllEmployees() {
        try {
            ResponseEntity<EmployeeApiResponse<List<Employee>>> response =
                    restTemplate.exchange(
                            BASE_URL,
                            HttpMethod.GET,
                            null,
                            new ParameterizedTypeReference<EmployeeApiResponse<List<Employee>>>() {}
                    );
            EmployeeApiResponse<List<Employee>> body = response.getBody();
            if (body == null || body.getData() == null) {
                throw new EmployeeApiException("Failed to fetch employees: empty response");
            }
            return body.getData();
        } catch (Exception e) {
            throw new EmployeeApiException("Error fetching all employees", e);
        }
    }

    public List<Employee> searchEmployees(String searchFragment) {
        String lowerCaseFragment = searchFragment.toLowerCase();

        return getAllEmployees().stream()
                .filter(e ->
                        (e.getName() != null && e.getName().toLowerCase().contains(lowerCaseFragment)) ||
                                (e.getTitle() != null && e.getTitle().toLowerCase().contains(lowerCaseFragment)) ||
                                (e.getEmail() != null && e.getEmail().toLowerCase().contains(lowerCaseFragment)) ||
                                (e.getAge() != null && e.getAge().toString().contains(lowerCaseFragment))
                )
                .collect(Collectors.toList());
    }

    public Employee getById(String id) {
        try {
            ResponseEntity<EmployeeApiResponse<Employee>> response =
                    restTemplate.exchange(
                            BASE_URL + "/" + id,
                            HttpMethod.GET,
                            null,
                            new ParameterizedTypeReference<EmployeeApiResponse<Employee>>() {}
                    );
            EmployeeApiResponse<Employee> body = response.getBody();
            if (body == null || body.getData() == null) {
                throw new EmployeeNotFoundException("Employee with id " + id + " not found");
            }
            return body.getData();
        } catch (HttpClientErrorException.NotFound e) {
            throw new EmployeeNotFoundException("Employee with id " + id + " not found");
        } catch (Exception e) {
            throw new EmployeeApiException("Error fetching employee by id " + id, e);
        }
    }

    public Integer getHighestSalary() {
        return getAllEmployees().stream()
                .map(Employee::getSalary)
                .max(Integer::compareTo)
                .orElseThrow(() -> new EmployeeApiException("No employees found to calculate highest salary"));
    }

    public List<String> getTopTenEmployees() {
        return getAllEmployees().stream()
                .sorted((e1, e2) -> e2.getSalary().compareTo(e1.getSalary()))
                .limit(10)
                .map(Employee::getName)
                .collect(Collectors.toList());
    }

    public Employee createEmployee(EmployeeCreateRequest request) {
        try {
            HttpEntity<EmployeeCreateRequest> entity = new HttpEntity<>(request);
            ResponseEntity<EmployeeApiResponse<Employee>> response =
                    restTemplate.exchange(
                            BASE_URL,
                            HttpMethod.POST,
                            entity,
                            new ParameterizedTypeReference<EmployeeApiResponse<Employee>>() {}
                    );
            EmployeeApiResponse<Employee> body = response.getBody();
            if (body == null || body.getData() == null) {
                throw new EmployeeApiException("Failed to create employee: empty response");
            }
            log.debug("Created employee: {}", body.getData());
            return body.getData();
        } catch (Exception e) {
            throw new EmployeeApiException("Error creating employee", e);
        }
    }

    public String deleteEmployee(String id) {
        try {
            ResponseEntity<EmployeeApiResponse<Boolean>> response =
                    restTemplate.exchange(
                            BASE_URL + "/" + id,
                            HttpMethod.DELETE,
                            null,
                            new ParameterizedTypeReference<EmployeeApiResponse<Boolean>>() {}
                    );

            EmployeeApiResponse<Boolean> body = response.getBody();
            if (body == null || body.getData() == null || !body.getData()) {
                throw new EmployeeNotFoundException("Employee with id " + id + " not found");
            }
            log.debug("Deleted Employee with ID: {}", body.getData());
            return "Deleted Employee with ID: " + id;
        } catch (HttpClientErrorException.NotFound e) {
            throw new EmployeeNotFoundException("Employee with id " + id + " not found");
        } catch (Exception e) {
            throw new EmployeeApiException("Error deleting employee with id " + id, e);
        }
    }
}
