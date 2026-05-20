package com.example.hn_ks24_cntt2_phanthuanthanh.repository;

import com.example.hn_ks24_cntt2_phanthuanthanh.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
}