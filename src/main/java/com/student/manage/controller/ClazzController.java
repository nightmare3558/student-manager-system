package com.student.manage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.student.manage.common.Result;
import com.student.manage.entity.Clazz;
import com.student.manage.service.ClazzService;
import com.student.manage.vo.ClazzVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/clazz")
public class ClazzController {

    @Autowired
    private ClazzService clazzService;

    @GetMapping("/list")
    public String list() {
        return "clazz/list";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String keyword) {
        IPage<ClazzVO> page = clazzService.pageList(pageNum, pageSize, keyword);
        Map<String, Object> data = new HashMap<>();
        data.put("count", page.getTotal());
        data.put("data", page.getRecords());
        return Result.success(data);
    }

    @GetMapping("/add")
    public String add() {
        return "clazz/add";
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<?> addSave(Clazz clazz) {
        boolean save = clazzService.save(clazz);
        return save ? Result.success() : Result.fail("新增失败");
    }

    @GetMapping("/edit/{classId}")
    public String edit(@PathVariable Integer classId, Model model) {
        Clazz clazz = clazzService.getById(classId);
        model.addAttribute("clazz", clazz);
        return "clazz/add";
    }

    @PostMapping("/edit")
    @ResponseBody
    public Result<?> editSave(Clazz clazz) {
        boolean update = clazzService.updateById(clazz);
        return update ? Result.success() : Result.fail("修改失败");
    }

    @PostMapping("/delete/{classId}")
    @ResponseBody
    public Result<?> delete(@PathVariable Integer classId) {
        boolean remove = clazzService.removeById(classId);
        return remove ? Result.success() : Result.fail("删除失败");
    }

}
