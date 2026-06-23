package com.student.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.student.manage.entity.Clazz;
import com.student.manage.entity.Student;
import com.student.manage.entity.SysUser;
import com.student.manage.mapper.ClazzMapper;
import com.student.manage.mapper.StudentMapper;
import com.student.manage.mapper.SysUserMapper;
import com.student.manage.service.StudentService;
import com.student.manage.util.Md5Util;
import com.student.manage.vo.StudentVO;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ClazzMapper clazzMapper;

    @Override
    public IPage<StudentVO> pageList(Integer pageNum, Integer pageSize, String keyword, Integer classId) {
        Page<Student> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Student::getStuId, keyword)
                    .or().like(Student::getPhone, keyword);
        }
        if (classId != null) {
            wrapper.eq(Student::getClassId, classId);
        }
        wrapper.orderByDesc(Student::getCreateTime);
        Page<Student> studentPage = page(page, wrapper);

        Page<StudentVO> voPage = new Page<>(pageNum, pageSize, studentPage.getTotal());
        List<StudentVO> voList = new ArrayList<>();

        List<Integer> userIds = new ArrayList<>();
        List<Integer> classIds = new ArrayList<>();
        for (Student student : studentPage.getRecords()) {
            if (student.getUserId() != null) {
                userIds.add(student.getUserId());
            }
            if (student.getClassId() != null) {
                classIds.add(student.getClassId());
            }
        }

        Map<Integer, String> userNameMap = new HashMap<>();
        Map<Integer, String> userEmailMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<SysUser> users = sysUserMapper.selectBatchIds(userIds);
            for (SysUser user : users) {
                userNameMap.put(user.getId(), user.getRealName());
                userEmailMap.put(user.getId(), user.getEmail());
            }
        }

        Map<Integer, String> classNameMap = new HashMap<>();
        if (!classIds.isEmpty()) {
            List<Clazz> clazzes = clazzMapper.selectBatchIds(classIds);
            for (Clazz clazz : clazzes) {
                classNameMap.put(clazz.getClassId(), clazz.getClassName());
            }
        }

        for (Student student : studentPage.getRecords()) {
            StudentVO vo = new StudentVO();
            BeanUtils.copyProperties(student, vo);
            if (student.getUserId() != null) {
                vo.setRealName(userNameMap.get(student.getUserId()));
                vo.setEmail(userEmailMap.get(student.getUserId()));
            }
            if (student.getClassId() != null) {
                vo.setClassName(classNameMap.get(student.getClassId()));
            }
            if (student.getSex() != null) {
                vo.setSexName(student.getSex() == 1 ? "男" : "女");
            }
            voList.add(vo);
        }

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public StudentVO getDetail(String stuId) {
        Student student = getById(stuId);
        if (student == null) {
            return null;
        }
        StudentVO vo = new StudentVO();
        BeanUtils.copyProperties(student, vo);

        if (student.getUserId() != null) {
            SysUser user = sysUserMapper.selectById(student.getUserId());
            if (user != null) {
                vo.setRealName(user.getRealName());
                vo.setEmail(user.getEmail());
            }
        }
        if (student.getClassId() != null) {
            Clazz clazz = clazzMapper.selectById(student.getClassId());
            if (clazz != null) {
                vo.setClassName(clazz.getClassName());
            }
        }
        if (student.getSex() != null) {
            vo.setSexName(student.getSex() == 1 ? "男" : "女");
        }
        return vo;
    }

    @Override
    public Student getByStuId(String stuId) {
        return getById(stuId);
    }

    @Override
    public Student getByUserId(Integer userId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getUserId, userId);
        return getOne(wrapper);
    }

    @Override
    @Transactional
    public boolean addStudent(StudentVO studentVO) {
        SysUser user = new SysUser();
        user.setUsername(studentVO.getStuId());
        user.setPassword(Md5Util.encrypt(StringUtils.hasText(studentVO.getPassword()) ? studentVO.getPassword() : "123456"));
        user.setRealName(studentVO.getRealName());
        user.setRole(3);
        user.setPhone(studentVO.getPhone());
        user.setEmail(studentVO.getEmail());
        user.setStatus(1);
        sysUserMapper.insert(user);

        Student student = new Student();
        BeanUtils.copyProperties(studentVO, student);
        student.setUserId(user.getId());
        return save(student);
    }

    @Override
    @Transactional
    public boolean updateStudent(StudentVO studentVO) {
        Student student = getById(studentVO.getStuId());
        if (student == null) {
            return false;
        }
        BeanUtils.copyProperties(studentVO, student);
        boolean studentUpdate = updateById(student);

        if (student.getUserId() != null) {
            SysUser user = sysUserMapper.selectById(student.getUserId());
            if (user != null) {
                user.setRealName(studentVO.getRealName());
                user.setPhone(studentVO.getPhone());
                user.setEmail(studentVO.getEmail());
                if (StringUtils.hasText(studentVO.getPassword())) {
                    user.setPassword(Md5Util.encrypt(studentVO.getPassword()));
                }
                sysUserMapper.updateById(user);
            }
        }
        return studentUpdate;
    }

    @Override
    public boolean importExcel(MultipartFile multipartFile) {
        List<Student> studentList = new ArrayList<>();
        try (InputStream is = multipartFile.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                Student student = new Student();
                student.setStuId(getCellValue(row.getCell(0)));
                String classIdStr = getCellValue(row.getCell(2));
                if (StringUtils.hasText(classIdStr)) {
                    student.setClassId(Integer.parseInt(classIdStr));
                }
                String sexStr = getCellValue(row.getCell(3));
                if (StringUtils.hasText(sexStr)) {
                    student.setSex("男".equals(sexStr) ? 1 : 2);
                }
                String birthdayStr = getCellValue(row.getCell(4));
                if (StringUtils.hasText(birthdayStr)) {
                    student.setBirthday(LocalDate.parse(birthdayStr, formatter));
                }
                student.setAddress(getCellValue(row.getCell(5)));
                student.setPhone(getCellValue(row.getCell(6)));
                String enrollmentStr = getCellValue(row.getCell(7));
                if (StringUtils.hasText(enrollmentStr)) {
                    student.setEnrollmentDate(LocalDate.parse(enrollmentStr, formatter));
                }
                studentList.add(student);
            }
            return saveBatch(studentList);
        } catch (IOException e) {
            throw new RuntimeException("Excel导入失败", e);
        }
    }

    @Override
    public List<Student> exportExcel(List<String> list) {
        if (list == null || list.isEmpty()) {
            return list();
        }
        return listByIds(list);
    }

    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                double numericValue = cell.getNumericCellValue();
                if (numericValue == Math.floor(numericValue)) {
                    return String.valueOf((long) numericValue);
                }
                return String.valueOf(numericValue);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }
}
