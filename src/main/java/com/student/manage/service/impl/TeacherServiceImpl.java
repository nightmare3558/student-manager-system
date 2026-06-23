package com.student.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.student.manage.entity.SysUser;
import com.student.manage.entity.Teacher;
import com.student.manage.mapper.SysUserMapper;
import com.student.manage.mapper.TeacherMapper;
import com.student.manage.service.TeacherService;
import com.student.manage.util.Md5Util;
import com.student.manage.vo.TeacherVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TeacherServiceImpl extends ServiceImpl<TeacherMapper, Teacher> implements TeacherService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public IPage<TeacherVO> pageList(Integer pageNum, Integer pageSize, String keyword) {
        Page<Teacher> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Teacher::getTeaId, keyword)
                    .or().like(Teacher::getSubject, keyword)
                    .or().like(Teacher::getTitle, keyword);
        }
        wrapper.orderByDesc(Teacher::getCreateTime);
        Page<Teacher> teacherPage = page(page, wrapper);

        Page<TeacherVO> voPage = new Page<>(pageNum, pageSize, teacherPage.getTotal());
        List<TeacherVO> voList = new ArrayList<>();

        List<Integer> userIds = new ArrayList<>();
        for (Teacher teacher : teacherPage.getRecords()) {
            if (teacher.getUserId() != null) {
                userIds.add(teacher.getUserId());
            }
        }

        Map<Integer, String> userNameMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<SysUser> users = sysUserMapper.selectBatchIds(userIds);
            for (SysUser user : users) {
                userNameMap.put(user.getId(), user.getRealName());
            }
        }

        for (Teacher teacher : teacherPage.getRecords()) {
            TeacherVO vo = new TeacherVO();
            BeanUtils.copyProperties(teacher, vo);
            if (teacher.getUserId() != null) {
                vo.setRealName(userNameMap.get(teacher.getUserId()));
            }
            if (teacher.getSex() != null) {
                vo.setSexName(teacher.getSex() == 1 ? "男" : "女");
            }
            voList.add(vo);
        }

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public TeacherVO getDetail(String teaId) {
        Teacher teacher = getById(teaId);
        if (teacher == null) {
            return null;
        }
        TeacherVO vo = new TeacherVO();
        BeanUtils.copyProperties(teacher, vo);

        if (teacher.getUserId() != null) {
            SysUser user = sysUserMapper.selectById(teacher.getUserId());
            if (user != null) {
                vo.setRealName(user.getRealName());
            }
        }
        if (teacher.getSex() != null) {
            vo.setSexName(teacher.getSex() == 1 ? "男" : "女");
        }
        return vo;
    }

    @Override
    public Teacher getByTeaId(String teaId) {
        return getById(teaId);
    }

    @Override
    @Transactional
    public boolean addTeacher(TeacherVO teacherVO) {
        SysUser user = new SysUser();
        user.setUsername(teacherVO.getTeaId());
        user.setPassword(Md5Util.encrypt(StringUtils.hasText(teacherVO.getPassword()) ? teacherVO.getPassword() : "123456"));
        user.setRealName(teacherVO.getRealName());
        user.setRole(2);
        user.setPhone(teacherVO.getPhone());
        user.setEmail(teacherVO.getEmail());
        user.setStatus(1);
        sysUserMapper.insert(user);

        Teacher teacher = new Teacher();
        BeanUtils.copyProperties(teacherVO, teacher);
        teacher.setUserId(user.getId());
        return save(teacher);
    }

    @Override
    @Transactional
    public boolean updateTeacher(TeacherVO teacherVO) {
        Teacher teacher = getById(teacherVO.getTeaId());
        if (teacher == null) {
            return false;
        }
        BeanUtils.copyProperties(teacherVO, teacher);
        boolean teacherUpdate = updateById(teacher);

        if (teacher.getUserId() != null) {
            SysUser user = sysUserMapper.selectById(teacher.getUserId());
            if (user != null) {
                user.setRealName(teacherVO.getRealName());
                user.setPhone(teacherVO.getPhone());
                user.setEmail(teacherVO.getEmail());
                if (StringUtils.hasText(teacherVO.getPassword())) {
                    user.setPassword(Md5Util.encrypt(teacherVO.getPassword()));
                }
                sysUserMapper.updateById(user);
            }
        }
        return teacherUpdate;
    }
}
