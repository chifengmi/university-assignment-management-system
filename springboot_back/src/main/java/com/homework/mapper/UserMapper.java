package com.homework.mapper;

import com.homework.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户数据访问层
 */
@Mapper
public interface UserMapper {

    User findByUsername(@Param("username") String username);

    User findById(@Param("id") Long id);

    /** 查询全部用户(管理员用) */
    java.util.List<User> findAll();

    int insert(User user);

    int updateById(User user);

    /**
     * 根据学号查询学生
     */
    User findByStudentNo(@Param("studentNo") String studentNo);
}
