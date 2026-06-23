package com.student.manage.controller;

import com.student.manage.entity.Notice;
import com.student.manage.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class IndexController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/")
    public String root() {
        return "redirect:/index";
    }

    @GetMapping("/index")
    public String index(Model model) {
        List<Notice> noticeList = noticeService.getLatestNotices(5);
        model.addAttribute("noticeList", noticeList);
        return "index";
    }

}
