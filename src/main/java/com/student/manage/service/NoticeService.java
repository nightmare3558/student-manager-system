package com.student.manage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manage.entity.Notice;

import java.util.List;

public interface NoticeService extends IService<Notice> {

    Page<Notice> pageList(Integer pageNum, Integer pageSize, Integer type);

    List<Notice> getLatestNotices(Integer limit);
}
