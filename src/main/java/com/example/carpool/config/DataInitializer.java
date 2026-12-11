package com.example.carpool.config;

import com.example.carpool.model.entity.Role;
import com.example.carpool.model.entity.UserRoles;
import com.example.carpool.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public DataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        for (UserRoles roleEnum : UserRoles.values()) {
            roleRepository.findByName(roleEnum).orElseGet(() -> {
                Role role = new Role(roleEnum);
                return roleRepository.save(role);
            });
        }
    }
}
