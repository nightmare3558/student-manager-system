package com.student.manage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.student.manage.common.Result;
import com.student.manage.service.TeacherService;
import com.student.manage.vo.TeacherVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    @GetMapping("/list")
    public String list() {
        return "teacher/list";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String keyword) {
        IPage<TeacherVO> page = teacherService.pageList(pageNum, pageSize, keyword);
        Map<String, Object> data = new HashMap<>();
        data.put("count", page.getTotal());
        data.put("data", page.getRecords());
        return Result.success(data);
    }

    @GetMapping("/add")
    public String add() {
        return "teacher/add";
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<?> addSave(TeacherVO teacherVO) {
        boolean save = teacherService.addTeacher(teacherVO);
        return save ? Result.success() : Result.fail("新增失败");
    }

    @GetMapping("/edit/{teaId}")
    public String edit(@PathVariable String teaId, Model model) {
        TeacherVO teacher = teacherService.getDetail(teaId);
        model.addAttribute("teacher", teacher);
        return "teacher/add";
    }

    @PostMapping("/edit")
    @ResponseBody
    public Result<?> editSave(TeacherVO teacherVO) {
        boolean update = teacherService.updateTeacher(teacherVO);
        return update ? Result.success() : Result.fail("修改失败");
    }

    @PostMapping("/delete/{teaId}")
    @ResponseBody
    public Result<?> delete(@PathVariable String teaId) {
        boolean remove = teacherService.removeById(teaId);
        return remove ? Result.success() : Result.fail("删除失败");
    }

}
