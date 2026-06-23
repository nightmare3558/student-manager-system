package com.student.manage.util;

import com.student.manage.entity.Student;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ExcelUtil {

    public static List<Student> readStudentExcel(InputStream inputStream) throws IOException {
        List<Student> list = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                continue;
            }
            Student student = new Student();
            student.setStuId(getCellStringValue(row.getCell(0)));
            student.setClassId(getCellIntValue(row.getCell(2)));
            student.setSex(getCellIntValue(row.getCell(3)));

            Cell birthdayCell = row.getCell(4);
            if (birthdayCell != null && birthdayCell.getCellType() == CellType.NUMERIC) {
                Date date = birthdayCell.getDateCellValue();
                student.setBirthday(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
            }

            student.setAddress(getCellStringValue(row.getCell(5)));
            student.setPhone(getCellStringValue(row.getCell(6)));

            Cell enrollmentCell = row.getCell(7);
            if (enrollmentCell != null && enrollmentCell.getCellType() == CellType.NUMERIC) {
                Date date = enrollmentCell.getDateCellValue();
                student.setEnrollmentDate(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
            }

            list.add(student);
        }

        workbook.close();
        return list;
    }

    public static void writeStudentExcel(OutputStream outputStream, List<Student> list) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("学生信息");

        Row headerRow = sheet.createRow(0);
        String[] headers = {"学号", "姓名", "班级ID", "性别", "生日", "地址", "电话", "入学日期"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        for (int i = 0; i < list.size(); i++) {
            Row row = sheet.createRow(i + 1);
            Student student = list.get(i);
            row.createCell(0).setCellValue(student.getStuId() != null ? student.getStuId() : "");
            row.createCell(2).setCellValue(student.getClassId() != null ? student.getClassId() : 0);
            row.createCell(3).setCellValue(student.getSex() != null ? student.getSex() : 0);
            row.createCell(5).setCellValue(student.getAddress() != null ? student.getAddress() : "");
            row.createCell(6).setCellValue(student.getPhone() != null ? student.getPhone() : "");
        }

        workbook.write(outputStream);
        workbook.close();
    }

    private static String getCellStringValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        } else if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf((long) cell.getNumericCellValue());
        }
        return "";
    }

    private static Integer getCellIntValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        } else if (cell.getCellType() == CellType.STRING) {
            try {
                return Integer.parseInt(cell.getStringCellValue());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

}
