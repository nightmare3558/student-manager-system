package com.student.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.student.manage.entity.Clazz;
import com.student.manage.entity.Score;
import com.student.manage.entity.Student;
import com.student.manage.entity.SysUser;
import com.student.manage.mapper.ClazzMapper;
import com.student.manage.mapper.ScoreMapper;
import com.student.manage.mapper.StudentMapper;
import com.student.manage.mapper.SysUserMapper;
import com.student.manage.service.ScoreService;
import com.student.manage.vo.ScoreVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ScoreServiceImpl extends ServiceImpl<ScoreMapper, Score> implements ScoreService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ClazzMapper clazzMapper;

    @Override
    public IPage<ScoreVO> pageList(Integer pageNum, Integer pageSize, String stuId, String subject) {
        Page<Score> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(stuId)) {
            wrapper.eq(Score::getStuId, stuId);
        }
        if (StringUtils.hasText(subject)) {
            wrapper.eq(Score::getSubject, subject);
        }
        wrapper.orderByDesc(Score::getCreateTime);
        Page<Score> scorePage = page(page, wrapper);

        Page<ScoreVO> voPage = new Page<>(pageNum, pageSize, scorePage.getTotal());
        List<ScoreVO> voList = new ArrayList<>();

        List<String> stuIds = new ArrayList<>();
        for (Score score : scorePage.getRecords()) {
            if (StringUtils.hasText(score.getStuId())) {
                stuIds.add(score.getStuId());
            }
        }

        Map<String, Student> studentMap = new HashMap<>();
        Map<Integer, String> userNameMap = new HashMap<>();
        Map<Integer, String> classNameMap = new HashMap<>();

        if (!stuIds.isEmpty()) {
            List<Student> students = studentMapper.selectBatchIds(stuIds);
            List<Integer> userIds = new ArrayList<>();
            List<Integer> classIds = new ArrayList<>();
            for (Student student : students) {
                studentMap.put(student.getStuId(), student);
                if (student.getUserId() != null) {
                    userIds.add(student.getUserId());
                }
                if (student.getClassId() != null) {
                    classIds.add(student.getClassId());
                }
            }

            if (!userIds.isEmpty()) {
                List<SysUser> users = sysUserMapper.selectBatchIds(userIds);
                for (SysUser user : users) {
                    userNameMap.put(user.getId(), user.getRealName());
                }
            }

            if (!classIds.isEmpty()) {
                List<Clazz> clazzes = clazzMapper.selectBatchIds(classIds);
                for (Clazz clazz : clazzes) {
                    classNameMap.put(clazz.getClassId(), clazz.getClassName());
                }
            }
        }

        for (Score score : scorePage.getRecords()) {
            ScoreVO vo = new ScoreVO();
            BeanUtils.copyProperties(score, vo);
            Student student = studentMap.get(score.getStuId());
            if (student != null) {
                if (student.getUserId() != null) {
                    vo.setRealName(userNameMap.get(student.getUserId()));
                }
                if (student.getClassId() != null) {
                    vo.setClassName(classNameMap.get(student.getClassId()));
                }
            }
            voList.add(vo);
        }

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public Map<String, Object> getClassStats(Integer classId, String subject) {
        Map<String, Object> result = new HashMap<>();
        LambdaQueryWrapper<Student> studentWrapper = new LambdaQueryWrapper<>();
        studentWrapper.eq(Student::getClassId, classId);
        List<Student> students = studentMapper.selectList(studentWrapper);

        if (students.isEmpty()) {
            result.put("total", 0);
            result.put("avgScore", BigDecimal.ZERO);
            result.put("maxScore", BigDecimal.ZERO);
            result.put("minScore", BigDecimal.ZERO);
            result.put("passCount", 0);
            result.put("excellentCount", 0);
            return result;
        }

        List<String> stuIds = new java.util.ArrayList<>();
        for (Student student : students) {
            stuIds.add(student.getStuId());
        }

        LambdaQueryWrapper<Score> scoreWrapper = new LambdaQueryWrapper<>();
        scoreWrapper.in(Score::getStuId, stuIds);
        if (StringUtils.hasText(subject)) {
            scoreWrapper.eq(Score::getSubject, subject);
        }
        List<Score> scores = list(scoreWrapper);

        int total = scores.size();
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal maxScore = BigDecimal.ZERO;
        BigDecimal minScore = new BigDecimal("100");
        int passCount = 0;
        int excellentCount = 0;

        for (Score score : scores) {
            BigDecimal s = score.getScore();
            sum = sum.add(s);
            if (s.compareTo(maxScore) > 0) {
                maxScore = s;
            }
            if (s.compareTo(minScore) < 0) {
                minScore = s;
            }
            if (s.compareTo(new BigDecimal("60")) >= 0) {
                passCount++;
            }
            if (s.compareTo(new BigDecimal("90")) >= 0) {
                excellentCount++;
            }
        }

        BigDecimal avgScore = total > 0 ? sum.divide(new BigDecimal(total), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        result.put("total", total);
        result.put("avgScore", avgScore);
        result.put("maxScore", maxScore);
        result.put("minScore", minScore);
        result.put("passCount", passCount);
        result.put("excellentCount", excellentCount);

        return result;
    }

    @Override
    public BigDecimal getStudentAvgScore(String stuId) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getStuId, stuId);
        List<Score> scores = list(wrapper);

        if (scores.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal sum = BigDecimal.ZERO;
        for (Score score : scores) {
            sum = sum.add(score.getScore());
        }

        return sum.divide(new BigDecimal(scores.size()), 2, RoundingMode.HALF_UP);
    }
}
