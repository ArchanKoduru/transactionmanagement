package com.example.accounts.dto;

import com.example.accounts.model.AccountType;
import com.example.accounts.validation.ValidAccountType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountRequestDTO {
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 50, message = "Name must be 3–50 characters")
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank
    private String email;

    @Min(value = 0, message = "Opening amount must be >= 0")
    private Double openingAmount;

    @NotNull(message = "Account type is required")
    private AccountType accountType;

    @Pattern(regexp = "\\d{10}", message = "Phone number must be 10 digits")
    private String phoneNumber;

    @Past(message = "DOB must be in the past")
    private LocalDate dob;
}