package com.student.manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.student.manage.entity.Student;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {
}
