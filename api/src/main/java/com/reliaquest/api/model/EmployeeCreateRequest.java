package com.reliaquest.api.model;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeCreateRequest {
    @NotBlank(message = "Name cannot be blank")
    private String name;

    @Min(value = 1, message = "Salary must be greater than 0")
    private Integer salary;

    @Min(value = 16, message = "Age must be at least 16")
    private Integer age;

    @NotBlank(message = "Title cannot be blank")
    private String title;

    @NotBlank(message = "Name cannot be blank")
    private String email;

}
