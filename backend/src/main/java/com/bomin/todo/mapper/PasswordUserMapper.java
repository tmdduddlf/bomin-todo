package com.bomin.todo.mapper;

import com.bomin.todo.model.PasswordUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PasswordUserMapper {
    PasswordUser findByUsername(String username);
    PasswordUser findById(Long id);
    java.util.List<PasswordUser> findAll();
    int insert(PasswordUser user);
    int update(PasswordUser user);
    int updateProfile(PasswordUser user);
    int normalizeProgress(@Param("id") Long id);
    int incrementStars(@Param("id") Long id);
    int delete(Long id);
}
