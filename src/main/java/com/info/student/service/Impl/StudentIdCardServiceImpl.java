package com.info.student.service.Impl;

import com.info.student.model.Student;
import com.info.student.model.StudentIdCard;
import com.info.student.repository.StudentIdCardRepository;
import com.info.student.service.StudentIdCardService;
import com.info.student.service.StudentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudentIdCardServiceImpl implements StudentIdCardService {

    private final StudentIdCardRepository cardRepo;
    private final StudentService studentService;

    @Override
    @Transactional
    public StudentIdCard create(String cardNumber, Long studentId) {
        // 1. Check for one-to-one constraint violation (a student should only have one card)
        if (cardRepo.findByStudentId(studentId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Student already has a Student ID Card.");
        }

        // 2. Retrieve the student.
        Student student = studentService.getById(studentId);

        // 3. Create the new card.
        StudentIdCard card = new StudentIdCard();
        card.setCardNumber(cardNumber);
        card.setStudent(student);

        try {
            return cardRepo.save(card);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Card number is already in use.");
        }
    }

    @Override
    public StudentIdCard getById(Long id) {
        return cardRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student ID Card not found."));
    }

    @Override
    public Optional<StudentIdCard> getByCardNumber(String cardNumber) {
        return cardRepo.findByCardNumber(cardNumber);
    }

    @Override
    public List<StudentIdCard> list() {
        return cardRepo.findAll();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        StudentIdCard card = getById(id);
        cardRepo.delete(card);
    }
}