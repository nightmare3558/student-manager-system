package com.student.manage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.student.manage.common.Result;
import com.student.manage.entity.Clazz;
import com.student.manage.entity.Score;
import com.student.manage.entity.Student;
import com.student.manage.entity.SysUser;
import com.student.manage.service.ClazzService;
import com.student.manage.service.ScoreService;
import com.student.manage.service.StudentService;
import com.student.manage.util.SessionUtil;
import com.student.manage.vo.ScoreVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/score")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private ClazzService clazzService;

    @Autowired
    private StudentService studentService;

    @GetMapping("/list")
    public String list(Model model) {
        List<Clazz> clazzList = clazzService.list();
        model.addAttribute("clazzList", clazzList);
        return "score/list";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String stuId,
                          @RequestParam(required = false) String subject) {
        IPage<ScoreVO> page = scoreService.pageList(pageNum, pageSize, stuId, subject);
        Map<String, Object> data = new HashMap<>();
        data.put("count", page.getTotal());
        data.put("data", page.getRecords());
        return Result.success(data);
    }

    @GetMapping("/add")
    public String add() {
        return "score/add";
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<?> addSave(Score score) {
        boolean save = scoreService.save(score);
        return save ? Result.success() : Result.fail("新增失败");
    }

    @GetMapping("/edit/{scoreId}")
    public String edit(@PathVariable Integer scoreId, Model model) {
        Score score = scoreService.getById(scoreId);
        model.addAttribute("score", score);
        return "score/add";
    }

    @PostMapping("/edit")
    @ResponseBody
    public Result<?> editSave(Score score) {
        boolean update = scoreService.updateById(score);
        return update ? Result.success() : Result.fail("修改失败");
    }

    @PostMapping("/delete/{scoreId}")
    @ResponseBody
    public Result<?> delete(@PathVariable Integer scoreId) {
        boolean remove = scoreService.removeById(scoreId);
        return remove ? Result.success() : Result.fail("删除失败");
    }

    @GetMapping("/my")
    public String myScores(Model model, HttpServletRequest request) {
        SysUser loginUser = SessionUtil.getLoginUser(request);
        if (loginUser != null && loginUser.getRole() == 3) {
            Student student = studentService.getByUserId(loginUser.getId());
            if (student != null) {
                model.addAttribute("stuId", student.getStuId());
            }
        }
        return "score/my";
    }

    @GetMapping("/stats")
    public String stats(Model model) {
        List<Clazz> clazzList = clazzService.list();
        model.addAttribute("clazzList", clazzList);
        return "score/stats";
    }

    @GetMapping("/stats/data")
    @ResponseBody
    public Result<?> statsData(@RequestParam(required = false) Integer classId,
                               @RequestParam(required = false) String subject) {
        Map<String, Object> stats = scoreService.getClassStats(classId, subject);
        return Result.success(stats);
    }

}
