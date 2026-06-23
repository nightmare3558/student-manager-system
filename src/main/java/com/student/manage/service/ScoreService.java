package com.student.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manage.entity.Score;
import com.student.manage.vo.ScoreVO;

import java.math.BigDecimal;
import java.util.Map;

public interface ScoreService extends IService<Score> {

    IPage<ScoreVO> pageList(Integer pageNum, Integer pageSize, String stuId, String subject);

    Map<String, Object> getClassStats(Integer classId, String subject);

    BigDecimal getStudentAvgScore(String stuId);
}
