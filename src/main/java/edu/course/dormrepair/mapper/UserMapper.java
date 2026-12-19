package edu.course.dormrepair.mapper;

import edu.course.dormrepair.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    @Select("SELECT id, username, role FROM users WHERE username = #{username}")
    User findByUsername(String username);
}
