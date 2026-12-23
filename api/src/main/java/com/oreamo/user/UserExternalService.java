package com.oreamo.user;

import java.util.List;
import java.util.Optional;

import com.oreamo.user.model.User;
import com.oreamo.user.model.UserSearch;
import com.oreamo.user.model.UsersSearch;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserExternalService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<User> getUsers(UsersSearch usersSearch) {
        return userRepository.selectUsers(usersSearch);
    }

    @Transactional(readOnly = true)
    public Optional<User> findUser(UserSearch userSearch) {
        return userRepository.selectUser(userSearch);
    }
}
