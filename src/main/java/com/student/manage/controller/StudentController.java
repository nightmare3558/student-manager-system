package com.student.manage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.student.manage.common.Result;
import com.student.manage.entity.Clazz;
import com.student.manage.entity.Student;
import com.student.manage.entity.SysUser;
import com.student.manage.service.ClazzService;
import com.student.manage.service.StudentService;
import com.student.manage.util.SessionUtil;
import com.student.manage.vo.StudentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private ClazzService clazzService;

    @GetMapping("/list")
    public String list(Model model) {
        List<Clazz> clazzList = clazzService.list();
        model.addAttribute("clazzList", clazzList);
        return "student/list";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Integer classId,
                          HttpServletRequest request) {
        SysUser loginUser = SessionUtil.getLoginUser(request);
        IPage<StudentVO> page = studentService.pageList(pageNum, pageSize, keyword, classId);
        Map<String, Object> data = new HashMap<>();
        data.put("count", page.getTotal());
        data.put("data", page.getRecords());
        return Result.success(data);
    }

    @GetMapping("/add")
    public String add(Model model) {
        List<Clazz> clazzList = clazzService.list();
        model.addAttribute("clazzList", clazzList);
        return "student/add";
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<?> addSave(StudentVO studentVO) {
        boolean save = studentService.addStudent(studentVO);
        return save ? Result.success() : Result.fail("新增失败");
    }

    @GetMapping("/edit/{stuId}")
    public String edit(@PathVariable String stuId, Model model) {
        StudentVO student = studentService.getDetail(stuId);
        List<Clazz> clazzList = clazzService.list();
        model.addAttribute("student", student);
        model.addAttribute("clazzList", clazzList);
        return "student/add";
    }

    @PostMapping("/edit")
    @ResponseBody
    public Result<?> editSave(StudentVO studentVO) {
        boolean update = studentService.updateStudent(studentVO);
        return update ? Result.success() : Result.fail("修改失败");
    }

    @PostMapping("/delete/{stuId}")
    @ResponseBody
    public Result<?> delete(@PathVariable String stuId) {
        boolean remove = studentService.removeById(stuId);
        return remove ? Result.success() : Result.fail("删除失败");
    }

    @GetMapping("/import")
    public String importPage() {
        return "student/import";
    }

    @PostMapping("/import")
    @ResponseBody
    public Result<?> doImport(@RequestParam("file") MultipartFile file) {
        try {
            boolean result = studentService.importExcel(file);
            return result ? Result.success() : Result.fail("导入失败");
        } catch (Exception e) {
            return Result.fail("导入失败：" + e.getMessage());
        }
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) List<String> ids, HttpServletResponse response) throws Exception {
        List<Student> list = studentService.exportExcel(ids);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("学生信息.xlsx", "UTF-8"));
        OutputStream outputStream = response.getOutputStream();
        com.student.manage.util.ExcelUtil.writeStudentExcel(outputStream, list);
        outputStream.flush();
        outputStream.close();
    }

}
