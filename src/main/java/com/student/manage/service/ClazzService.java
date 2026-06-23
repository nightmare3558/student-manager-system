package com.student.manage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manage.entity.Clazz;
import com.student.manage.vo.ClazzVO;

public interface ClazzService extends IService<Clazz> {

    IPage<ClazzVO> pageList(Integer pageNum, Integer pageSize, String keyword);
}
