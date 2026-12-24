package com.oreamo.authority;

import java.util.Optional;

import com.oreamo.authority.model.Role;
import com.oreamo.authority.model.RoleSearch;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoleProvider {

    private final RoleRepository roleRepository;

    @Transactional(readOnly = true)
    public Optional<Role> findRole(RoleSearch roleSearch) {
        return roleRepository.selectRole(roleSearch);
    }
}
