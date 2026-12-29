
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.DepartmentDto;
import com.bezy.school_system.dtos.RegisterDepartmentRequest;
import com.bezy.school_system.dtos.UpdateDepartmentRequest;
import com.bezy.school_system.entities.Department;
import com.bezy.school_system.mappers.DepartmentMapper;
import com.bezy.school_system.repositories.DepartmentRepository;
import com.bezy.school_system.repositories.TeacherRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final TeacherRepository teacherRepository;
    private final ActivityLogService activityLogService;

    public DepartmentService(
            DepartmentRepository departmentRepository,
            DepartmentMapper departmentMapper,
            TeacherRepository teacherRepository,
            ActivityLogService activityLogService
    ) {
        this.departmentRepository = departmentRepository;
        this.departmentMapper = departmentMapper;
        this.teacherRepository = teacherRepository;
        this.activityLogService = activityLogService;
    }

    public Department createDepartment(
            RegisterDepartmentRequest request
    ) {
        Department department = new Department();

        department.setName(request.getName());
        department.setId(request.getId());
        department.setMembers(request.getMembers());

        Department savedDepartment =
                departmentRepository.save(department);

        activityLogService.logActivity(
                "CREATE",
                "DEPARTMENT",
                savedDepartment.getId(),
                "Created department: " + savedDepartment.getName()
        );

        return savedDepartment;
    }

    public ResponseEntity<?> updateDepartmentById(
            Long id,
            UpdateDepartmentRequest request
    ) {
        var department = departmentRepository.findById(id).orElse(null);

        if (department == null) {
            return ResponseEntity.notFound().build();
        }

        departmentMapper.update(request, department);
        departmentRepository.save(department);

        activityLogService.logActivity(
                "UPDATE",
                "DEPARTMENT",
                department.getId(),
                "Updated department: " + department.getName()
        );

        return ResponseEntity.ok().build();
    }

    public Iterable<DepartmentDto> getAllDepartments() {
        return departmentRepository.findAll()
                .stream()
                .map(departmentMapper::toDto)
                .toList();
    }

    public ResponseEntity<?> getDepartmentById(Long id) {
        var department = departmentRepository.findById(id).orElse(null);

        if (department == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(departmentMapper.toDto(department));
    }

    public ResponseEntity<?> deleteDepartmentById(Long id) {
        var department = departmentRepository.findById(id).orElse(null);

        if (department == null) {
            return ResponseEntity.notFound().build();
        }

        activityLogService.logActivity(
                "DELETE",
                "DEPARTMENT",
                department.getId(),
                "Deleted department: " + department.getName()
        );

        departmentRepository.delete(department);

        return ResponseEntity.ok().build();
    }
}
