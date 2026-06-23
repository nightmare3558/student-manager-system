package com.student.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.student.manage.entity.Clazz;
import com.student.manage.mapper.ClazzMapper;
import com.student.manage.service.ClazzService;
import com.student.manage.vo.ClazzVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class ClazzServiceImpl extends ServiceImpl<ClazzMapper, Clazz> implements ClazzService {

    @Override
    public IPage<ClazzVO> pageList(Integer pageNum, Integer pageSize, String keyword) {
        Page<Clazz> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Clazz> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Clazz::getClassName, keyword)
                    .or().like(Clazz::getGrade, keyword);
        }
        wrapper.orderByDesc(Clazz::getCreateTime);
        Page<Clazz> clazzPage = page(page, wrapper);

        Page<ClazzVO> voPage = new Page<>(pageNum, pageSize, clazzPage.getTotal());
        List<ClazzVO> voList = new ArrayList<>();
        for (Clazz clazz : clazzPage.getRecords()) {
            ClazzVO vo = new ClazzVO();
            BeanUtils.copyProperties(clazz, vo);
            voList.add(vo);
        }
        voPage.setRecords(voList);
        return voPage;
    }
}
