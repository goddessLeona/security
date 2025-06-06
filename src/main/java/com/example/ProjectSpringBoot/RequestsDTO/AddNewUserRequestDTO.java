package com.example.ProjectSpringBoot.RequestsDTO;

import com.example.ProjectSpringBoot.CustomValidation.OnlyText;
import com.example.ProjectSpringBoot.CustomValidation.UniqueEmail;
import com.example.ProjectSpringBoot.CustomValidation.UniqueUserName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AddNewUserRequestDTO {

    @NotBlank(message = "First name is required")
    private String first_name;
    @NotBlank(message = "Last name is required")
    private String last_name;

    @NotBlank
    @UniqueEmail
    @Email(message = "must be a valid email")
    private String email;
    @NotBlank
    @UniqueUserName
    private String userName;

    @NotBlank
    @Size(min = 7, message = "Password must be at least 7 characters long")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).*$",
    message = "Password must contain at least one uppercase letter and one digit")
    private String password;

    @NotBlank(message = "city is required")
    @OnlyText
    private String city;
    @NotBlank(message = "state is required")
    @OnlyText
    private String state;

    public AddNewUserRequestDTO() {
    }

    public AddNewUserRequestDTO(String first_name, String last_name, String email, String userName, String password, String city, String state) {
        this.first_name = first_name;
        this.last_name = last_name;
        this.email = email;
        this.userName = userName;
        this.password = password;
        this.city = city;
        this.state = state;
    }

    public String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(String first_name) {
        this.first_name = first_name;
    }

    public String getLast_name() {
        return last_name;
    }

    public void setLast_name(String last_name) {
        this.last_name = last_name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
