package com.oreamo.user;

import java.util.Optional;

import com.github.pagehelper.Page;
import com.oreamo.user.model.User;
import com.oreamo.user.model.UserArchive;
import com.oreamo.user.model.UserDelete;
import com.oreamo.user.model.UserPasswordUpdate;
import com.oreamo.user.model.UserProfileImageUpdate;
import com.oreamo.user.model.UserRestore;
import com.oreamo.user.model.UserSave;
import com.oreamo.user.model.UserSearch;
import com.oreamo.user.model.UserUpdate;
import com.oreamo.user.model.UsersSearch;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserRepository {

    Page<User> selectUsers(UsersSearch usersSearch);

    Optional<User> selectUser(UserSearch userSearch);

    boolean existsUser(String username);

    int insertUser(UserSave userSave);

    int updateUser(UserUpdate userUpdate);

    int updateUserPassword(UserPasswordUpdate userPasswordUpdate);

    int updateUserProfileImage(UserProfileImageUpdate userProfileImageUpdate);

    int archiveUser(UserArchive userArchive);

    int restoreUser(UserRestore userRestore);

    int deleteUser(UserDelete userDelete);
}
