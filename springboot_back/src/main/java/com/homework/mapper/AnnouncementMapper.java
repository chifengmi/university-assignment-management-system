package com.homework.mapper;

import com.homework.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AnnouncementMapper {

    List<Announcement> findByCourseId(@Param("courseId") Long courseId);

    int insert(Announcement announcement);

    int deleteById(@Param("id") Long id);
}