package ru.practicum.shareit.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserDto {
    private long id;

    @NotBlank(groups = Create.class, message = "Имя не может быть пустым")
    private String name;

    @NotBlank(groups = Create.class, message = "Электронная почта не может быть пустой")
    @Email(groups = {Create.class, Update.class},
            message = "Электронная почта должна содержать символ @ и соответствовать формату")
    private String email;
}
