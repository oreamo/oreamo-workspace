package com.oreamo.authority;

import java.util.Optional;

import com.oreamo.authority.model.Role;
import com.oreamo.authority.model.RoleSearch;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoleProvider {

    private final RoleRepository roleRepository;

    @Transactional(readOnly = true)
    public Role getRole(RoleSearch roleSearch) {
        Optional<Role> foundRole = roleRepository.selectRole(roleSearch);

        return foundRole.orElseThrow(() -> new RestException(
                TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Authority.Label.ROLE));
    }
}
