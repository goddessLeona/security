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
    @Size(max =50, message = "First name can not be longer than 50 characters")
    @OnlyText(message="First name can not contain nr")
    private String first_name;

    @NotBlank(message = "Last name is required")
    @Size(max =50, message = "Last name can not be longer than 50 characters")
    @OnlyText(message="Last name can not contain nr")
    private String last_name;

    @NotBlank(message = "email is required")
    @UniqueEmail
    @Size(max =100, message = "Please use an email that do not exceed 100 characters")
    @Email(message = "must be a valid email")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Email must be a valid format (e.g. test@example.com)")
    private String email;

    @NotBlank(message= "Username is required")
    @UniqueUserName
    @Size(min =3, max= 50, message = "Username must be between 3 and 50 characters")
    private String userName;

    @NotBlank
    @Size(min = 8, max= 50, message = "Password must be between 8 and 50 characters long")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).*$",
    message = "Have to contain at least one uppercase letter and one digit")
    private String password;

    @NotBlank(message = "city is required")
    @OnlyText(message="Name of city can not contain any numbers")
    @Size(max =50, message = "Name of city can not be longer than 50 characters")
    private String city;

    @NotBlank(message = "state is required")
    @Size(max =50, message = "The state name can not be longer than 50 characters")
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
