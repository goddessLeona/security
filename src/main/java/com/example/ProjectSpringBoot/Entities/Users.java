package com.example.ProjectSpringBoot.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column( name = "first_Name")
    private String firstName;

    @Column( name = "last_name")
    private String lastName;

    private String email;

    @Column(unique = true, nullable = false)
    private String userName;

    @Column (nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean enabled = true;

    //FK many to one... many side on users side
    //fetch to get old location data using id when adding a new user if needed
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private Locations location;

    @OneToMany(mappedBy = "user")
    private List<UsersPlants>usersPlants= new ArrayList<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name= "role_id")
    )

    private Set<Role> roles = new HashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "offeredByUser")
    private List<Exchange_offers> byUsers;

    @JsonIgnore
    @OneToMany(mappedBy = "offeredToUser")
    private List<Exchange_offers> toUsers;

    @Column(name = "registration_date")
    private LocalDateTime registrationAt;

    @JsonIgnore
    @OneToMany(mappedBy = "ownerUser")
    private List<Exchange_items>exchangeItem;

    public Users() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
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

    public Locations getLocation() {
        return location;
    }

    public void setLocation(Locations location) {
        this.location = location;
    }

    public List<UsersPlants> getUsersPlants() {
        return usersPlants;
    }

    public void setUsersPlants(List<UsersPlants> usersPlants) {
        this.usersPlants = usersPlants;
    }

    public List<Exchange_offers> getByUsers() {
        return byUsers;
    }

    public void setByUsers(List<Exchange_offers> byUsers) {
        this.byUsers = byUsers;
    }

    public List<Exchange_offers> getToUsers() {
        return toUsers;
    }

    public void setToUsers(List<Exchange_offers> toUsers) {
        this.toUsers = toUsers;
    }

    public LocalDateTime getRegistrationAt() {
        return registrationAt;
    }

    public void setRegistrationAt(LocalDateTime registrationAt) {
        this.registrationAt = registrationAt;
    }

    public List<Exchange_items> getExchangeItem() {
        return exchangeItem;
    }

    public void setExchangeItem(List<Exchange_items> exchangeItem) {
        this.exchangeItem = exchangeItem;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public Set<Role> getRoles() {
        return roles;
    }
}
