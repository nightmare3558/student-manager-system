package com.student.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manage.entity.Student;
import com.student.manage.vo.StudentVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface StudentService extends IService<Student> {

    IPage<StudentVO> pageList(Integer pageNum, Integer pageSize, String keyword, Integer classId);

    StudentVO getDetail(String stuId);

    Student getByStuId(String stuId);

    Student getByUserId(Integer userId);

    boolean addStudent(StudentVO studentVO);

    boolean updateStudent(StudentVO studentVO);

    boolean importExcel(MultipartFile multipartFile);

    List<Student> exportExcel(List<String> list);
}
