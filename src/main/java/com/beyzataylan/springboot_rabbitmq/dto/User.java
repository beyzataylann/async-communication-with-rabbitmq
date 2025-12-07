package com.beyzataylan.springboot_rabbitmq.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data

public class User {

    @Min(1)
    private int id;
    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;
}
