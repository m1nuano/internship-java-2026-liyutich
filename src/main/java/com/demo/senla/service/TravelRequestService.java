package com.demo.senla.service;

import com.demo.senla.dao.criteria.TravelRequestCriteriaDao;
import com.demo.senla.dao.jpql.TravelRequestJpqlDao;
import com.demo.senla.dao.specification.TravelRequestFilter;
import com.demo.senla.dao.specification.TravelRequestSpecificationDao;
import com.demo.senla.dto.TravelRequestDto;
import com.demo.senla.entity.Department;
import com.demo.senla.entity.Employee;
import com.demo.senla.entity.TravelRequest;
import com.demo.senla.entity.TravelRequestStatus;
import com.demo.senla.mapping.TravelRequestMapper;
import com.demo.senla.metrics.TravelRequestCreatedEvent;
import com.demo.senla.metrics.TravelRequestStatusChangedEvent;
import com.demo.senla.notification.NotificationChannel;
import com.demo.senla.repository.DepartmentRepository;
import com.demo.senla.repository.EmployeeRepository;
import com.demo.senla.repository.TravelRequestRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TravelRequestService {

    private final TravelRequestRepository travelRequestRepository;
    private final RequestHistoryService requestHistoryService;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final TravelRequestMapper travelRequestMapper;
    private final TravelRequestSpecificationDao travelRequestSpecificationDao;
    private final TravelRequestJpqlDao travelRequestJpqlDao;
    private final TravelRequestCriteriaDao travelRequestCriteriaDao;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<TravelRequestDto> findAll() {
        return travelRequestRepository.findAll()
                .stream()
                .map(travelRequestMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<TravelRequestDto> search(TravelRequestFilter filter, Pageable pageable) {
        return travelRequestSpecificationDao.search(filter, pageable)
                .map(travelRequestMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<TravelRequestDto> findByDepartmentCodeJpql(String departmentCode, Pageable pageable) {
        return travelRequestJpqlDao.findByDepartmentCode(departmentCode, pageable)
                .map(travelRequestMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<TravelRequestDto> findByStatusAndDestinationCriteria(TravelRequestStatus status,
                                                                   String destination, Pageable pageable) {
        return travelRequestCriteriaDao.findByStatusAndDestination(status, destination, pageable)
                .map(travelRequestMapper::toDto);
    }

    @Transactional(readOnly = true)
    public TravelRequestDto findById(Long id) {
        return travelRequestMapper.toDto(findEntity(id));
    }

    public TravelRequestDto create(TravelRequestDto dto) {
        TravelRequest request = travelRequestMapper.toEntity(dto);
        setReferences(request, dto.employeeId(), dto.departmentId());

        TravelRequest savedRequest = travelRequestRepository.save(request);
        eventPublisher.publishEvent(new TravelRequestCreatedEvent(savedRequest.getId()));
        return travelRequestMapper.toDto(savedRequest);
    }

    public TravelRequestDto update(Long id, TravelRequestDto dto) {
        TravelRequest request = travelRequestRepository.findForUpdateById(id)
                .orElseThrow(() -> new EntityNotFoundException("Travel request not found: " + id));
        TravelRequestStatus oldStatus = request.getStatus();
        if (oldStatus == TravelRequestStatus.APPROVED || oldStatus == TravelRequestStatus.REJECTED) {
            throw new IllegalArgumentException("Travel request in status " + oldStatus + " cannot be changed");
        }

        travelRequestMapper.updateEntity(dto, request);
        setReferences(request, dto.employeeId(), dto.departmentId());
        travelRequestRepository.flush();

        if (oldStatus != request.getStatus()) {
            requestHistoryService.saveStatusChange(request, oldStatus);
            NotificationChannel channel = Objects.requireNonNullElse(dto.notificationChannel(), NotificationChannel.REST);
            eventPublisher.publishEvent(new TravelRequestStatusChangedEvent(
                    request.getId(), oldStatus, request.getStatus(), UUID.randomUUID(), channel));
        }

        return travelRequestMapper.toDto(request);
    }

    public void delete(Long id) {
        TravelRequest request = findEntity(id);
        travelRequestRepository.delete(request);
    }

    private TravelRequest findEntity(Long id) {
        return travelRequestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Travel request not found: " + id));
    }

    private void setReferences(TravelRequest request, Long employeeId, Long departmentId) {
        if (employeeId == null) {
            request.setEmployee(null);
        } else if (request.getEmployee() == null || !employeeId.equals(request.getEmployee().getId())) {
            Employee employee = employeeRepository.findById(employeeId)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Employee not found: " + employeeId));
            request.setEmployee(employee);
        }

        if (departmentId == null) {
            request.setDepartment(null);
        } else if (request.getDepartment() == null || !departmentId.equals(request.getDepartment().getId())) {
            Department department = departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Department not found: " + departmentId));
            request.setDepartment(department);
        }
    }
}
