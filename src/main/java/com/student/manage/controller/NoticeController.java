package com.student.manage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.manage.common.Result;
import com.student.manage.entity.Notice;
import com.student.manage.entity.SysUser;
import com.student.manage.service.NoticeService;
import com.student.manage.util.SessionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/list")
    public String list() {
        return "notice/list";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) Integer type) {
        Page<Notice> page = noticeService.pageList(pageNum, pageSize, type);
        Map<String, Object> data = new HashMap<>();
        data.put("count", page.getTotal());
        data.put("data", page.getRecords());
        return Result.success(data);
    }

    @GetMapping("/add")
    public String add() {
        return "notice/add";
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<?> addSave(Notice notice, HttpServletRequest request) {
        SysUser loginUser = SessionUtil.getLoginUser(request);
        if (loginUser != null) {
            notice.setAuthorId(loginUser.getId());
            notice.setAuthorName(loginUser.getRealName());
        }
        boolean save = noticeService.save(notice);
        return save ? Result.success() : Result.fail("新增失败");
    }

    @GetMapping("/edit/{noticeId}")
    public String edit(@PathVariable Integer noticeId, Model model) {
        Notice notice = noticeService.getById(noticeId);
        model.addAttribute("notice", notice);
        return "notice/add";
    }

    @PostMapping("/edit")
    @ResponseBody
    public Result<?> editSave(Notice notice) {
        boolean update = noticeService.updateById(notice);
        return update ? Result.success() : Result.fail("修改失败");
    }

    @PostMapping("/delete/{noticeId}")
    @ResponseBody
    public Result<?> delete(@PathVariable Integer noticeId) {
        boolean remove = noticeService.removeById(noticeId);
        return remove ? Result.success() : Result.fail("删除失败");
    }

    @GetMapping("/detail/{noticeId}")
    public String detail(@PathVariable Integer noticeId, Model model) {
        Notice notice = noticeService.getById(noticeId);
        model.addAttribute("notice", notice);
        return "notice/detail";
    }

}
