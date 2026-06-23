package com.student.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manage.entity.Teacher;
import com.student.manage.vo.TeacherVO;

public interface TeacherService extends IService<Teacher> {

    IPage<TeacherVO> pageList(Integer pageNum, Integer pageSize, String keyword);

    TeacherVO getDetail(String teaId);

    Teacher getByTeaId(String teaId);

    boolean addTeacher(TeacherVO teacherVO);

    boolean updateTeacher(TeacherVO teacherVO);
}
