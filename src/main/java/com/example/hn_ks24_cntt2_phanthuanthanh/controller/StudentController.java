package com.example.hn_ks24_cntt2_phanthuanthanh.controller;

import com.example.hn_ks24_cntt2_phanthuanthanh.entity.Student;
import com.example.hn_ks24_cntt2_phanthuanthanh.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    // GET ALL - Lấy toàn bộ danh sách sinh viên
    @GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<List<Student>> getAllStudents() {
        List<Student> students = studentRepository.findAll();
        return new ResponseEntity<>(students, HttpStatus.OK);
    }

    // GET BY ID - Lấy thông tin chi tiết sinh viên theo ID (Trả 404 nếu không thấy)
    @GetMapping(value = "/{id}", produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Optional<Student> studentOptional = studentRepository.findById(id);
        if (studentOptional.isPresent()) {
            return new ResponseEntity<>(studentOptional.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // POST - Thêm mới một sinh viên (Id tự tăng từ DB)
    @PostMapping(
            consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE }
    )
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        try {
            student.setId(null); // Đảm bảo ID trống để kích hoạt AUTO_INCREMENT
            Student newStudent = studentRepository.save(student);
            return new ResponseEntity<>(newStudent, HttpStatus.CREATED); // 201 Created
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    // PUT - Cập nhật toàn bộ thông tin bản ghi sinh viên
    @PutMapping(value = "/{id}",
            consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE }
    )
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student studentDetails) {
        Optional<Student> studentOptional = studentRepository.findById(id);

        if (studentOptional.isPresent()) {
            Student currentStudent = studentOptional.get();
            currentStudent.setFullName(studentDetails.getFullName());
            currentStudent.setEmail(studentDetails.getEmail());
            currentStudent.setGpa(studentDetails.getGpa());

            Student savedStudent = studentRepository.save(currentStudent);
            return new ResponseEntity<>(savedStudent, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // PATCH - Chỉ cập nhật những trường được gửi lên trong Request Body
    @PatchMapping(value = "/{id}",
            consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE },
            produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE }
    )
    public ResponseEntity<Student> patchStudent(@PathVariable Long id, @RequestBody Map<String, Object> fieldUpdates) {
        Optional<Student> studentOptional = studentRepository.findById(id);

        if (studentOptional.isPresent()) {
            Student targetStudent = studentOptional.get();

            if (fieldUpdates.containsKey("fullName")) {
                targetStudent.setFullName((String) fieldUpdates.get("fullName"));
            }
            if (fieldUpdates.containsKey("email")) {
                targetStudent.setEmail((String) fieldUpdates.get("email"));
            }
            if (fieldUpdates.containsKey("gpa")) {
                Object rawGpa = fieldUpdates.get("gpa");
                if (rawGpa instanceof Integer) {
                    targetStudent.setGpa(((Integer) rawGpa).doubleValue());
                } else if (rawGpa instanceof Double) {
                    targetStudent.setGpa((Double) rawGpa);
                }
            }

            Student patchedStudent = studentRepository.save(targetStudent);
            return new ResponseEntity<>(patchedStudent, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // DELETE - Xóa sinh viên khỏi DB theo ID (Không trả về nội dung Body)
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteStudent(@PathVariable Long id) {
        Optional<Student> studentOptional = studentRepository.findById(id);
        if (studentOptional.isPresent()) {
            studentRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}