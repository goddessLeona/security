package com.example.ProjectSpringBoot.Security;

import com.example.ProjectSpringBoot.Entities.Users;
import com.example.ProjectSpringBoot.Repository.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CustomerUserDetailsService implements UserDetailsService {

    @Autowired
    private UsersRepository usersRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Users user = usersRepository.findByUserName(username)
                .orElseThrow(()-> new UsernameNotFoundException("User not found"));

        Set<GrantedAuthority>authorities = user.getRoles().stream()
                .map(role-> new SimpleGrantedAuthority(role.getRole()))
                .collect(Collectors.toSet());

        return new CustomUserDetails(
                user.getId(),
                user.getUserName(),
                user.getPassword(),
                user.isEnabled(),
                authorities
        );

    }

}
