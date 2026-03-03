package com.example.ezrx.service;

import com.example.ezrx.model.auth.User;
import com.example.ezrx.repositories.auth.UserRepository;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepository repository;
    public UserService(UserRepository repository) {
        this.repository = repository;
    }
    // Get By ID
    public Optional<User> getUserById(String Id) {
        return repository.findById(Id);
    }
}
