package com.example.demo.service.impl;

import com.example.demo.dto.AddStudentRequestDto;
import com.example.demo.dto.StudentDto;
import com.example.demo.dto.StudentWithTeacherDto;
import com.example.demo.entity.Student;
import com.example.demo.entity.Teacher;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.StudentRepo;
import com.example.demo.repository.TeacherRepo;
import com.example.demo.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepo studentRepo;
    private final TeacherRepo teacherRepo;
    private final ModelMapper modelMapper;

    @Override
    public List<StudentDto> getAllStudents(){
        List<Student> students = studentRepo.findAll();
        List<StudentDto> studentDtoList = students.stream().map(student-> modelMapper.map(student,StudentDto.class)).toList();
        return studentDtoList;
    }

    @Override
    public List<StudentWithTeacherDto> getAllStudentsTeacher(){
        List<Student> students =studentRepo.findAll();
        List<StudentWithTeacherDto> studentTeacherDtos = students.stream().map(student -> {
                                                     StudentWithTeacherDto studentTeacherDto=modelMapper.map(student, StudentWithTeacherDto.class);
                                                     if(student.getTeachers()!=null){
                                                         List<String> teacherNames = student.getTeachers().stream().map(Teacher::getName).toList();
                                                         studentTeacherDto.setTeacherName(teacherNames);
                                                     } else {
                                                         studentTeacherDto.setTeacherName(List.of("no teacher name found"));
                                                     }
                                                     return studentTeacherDto;}).toList();
        return studentTeacherDtos;
    }

    @Override
    public void assignTeachertoStudent(Long studentId, Long teacherId) {
        Student student = studentRepo.findById(studentId).orElseThrow(()->new ResourceNotFoundException("Student Id not found"));
        Teacher teacher = teacherRepo.findById(teacherId).orElseThrow(()->new ResourceNotFoundException("Teacher Id not found"));

        if (student.getTeachers()==null){
            student.setTeachers(new ArrayList<>());
        }

        if (!student.getTeachers().contains(teacher)){
            student.getTeachers().add(teacher);
            studentRepo.save(student);
        }
        else
            throw new IllegalArgumentException("Student Teacher relation already exists");
    }

    @Override
    public void removeTeacherFromStudent(Long studentId, Long teacherId) {
        Student student = studentRepo.findById(studentId).orElseThrow(()->new ResourceNotFoundException("Student Id not found"));
        Teacher teacher = teacherRepo.findById(teacherId).orElseThrow(()->new ResourceNotFoundException("Teacher Id not found"));

        if (student.getTeachers()==null){
            student.setTeachers(new ArrayList<>());
        }

        if (student.getTeachers().contains(teacher)){
            student.getTeachers().remove(teacher);
            studentRepo.save(student);
        }
        else
            throw new ResourceNotFoundException("No such relationship exists");
    }

    @Override
    public  StudentDto getStudentsByEmail(String email){
        Student students = studentRepo.findByEmail(email).orElseThrow(()-> new ResourceNotFoundException("Student not found by Id"));
        StudentDto studentDto =  modelMapper.map(students, StudentDto.class);

        return studentDto;
    }

    @Override
    public StudentDto createNewStudent(AddStudentRequestDto addStudentRequestDto) {
        Student newStudent = modelMapper.map(addStudentRequestDto,Student.class);
        Student student = studentRepo.save(newStudent);
        return modelMapper.map(student,StudentDto.class);
    }

    @Override
    public void deleteStudentbyId(Long id) {
        if (studentRepo.existsById(id))
            studentRepo.deleteById(id);
        else
            throw new ResourceNotFoundException("Student does not exist");
    }

    @Override
    public StudentDto updateStudentbyId(Long id, AddStudentRequestDto addStudentRequestDto) {
            Student student = studentRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("Student not found "));
            modelMapper.map(addStudentRequestDto,student);
            student = studentRepo.save(student);
            return modelMapper.map(student,StudentDto.class);
    }

    @Override
    public StudentDto updateStudentPartialbyId(Long id, Map<String, Object> updates) {
        Student student = studentRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("Student not found "));
        updates.forEach((field,value)->{
            switch (field) {
                case "name":
                    student.setName((String) value);
                    break;
                case "email":
                    student.setEmail((String) value);
                    break;
                default:
                    throw new IllegalArgumentException("field is not supported");
            }
        });
        Student savedStudent = studentRepo.save(student);
        return modelMapper.map(savedStudent,StudentDto.class);
    }
}
