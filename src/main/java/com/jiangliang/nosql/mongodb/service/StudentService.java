package com.jiangliang.nosql.mongodb.service;

import com.jiangliang.nosql.mongodb.dao.StudentDao;
import com.jiangliang.nosql.mongodb.domain.Student;

import java.util.List;
import java.util.Optional;

public class StudentService {
    private final StudentDao studentDao;

    public StudentService(StudentDao studentDao) {
        this.studentDao = studentDao;
    }

    public void addStudent(Student student) {
        studentDao.insert(student);
    }

    public Optional<Student> findById(String id) {
        return studentDao.findById(id);
    }

    public List<Student> findByMajor(String major, int page, int pageSize) {
        int skip = Math.max(page - 1, 0) * Math.max(pageSize, 1);
        return studentDao.findByMajor(major, skip, pageSize);
    }

    public void completePractice(String id, String tag) {
        studentDao.markPracticeCompleted(id, tag);
    }

    public void updatePhone(String id, String phone) {
        studentDao.updatePhone(id, phone);
    }

    public void deleteStudent(String id) {
        studentDao.deleteById(id);
    }
}
