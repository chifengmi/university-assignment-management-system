package com.homework.service;

import com.homework.entity.Announcement;
import com.homework.mapper.AnnouncementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    public List<Announcement> findByCourseId(Long courseId) {
        return announcementMapper.findByCourseId(courseId);
    }

    public void publish(Long courseId, Long publisherId, String title, String content) {
        Announcement a = new Announcement();
        a.setCourseId(courseId);
        a.setPublisherId(publisherId);
        a.setTitle(title);
        a.setContent(content);
        announcementMapper.insert(a);
    }

    public void delete(Long id) {
        announcementMapper.deleteById(id);
    }
}