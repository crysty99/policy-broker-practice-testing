package learning.assignment_insurance.controller;

import jakarta.validation.Valid;
//import learning.assignment_insurance.dto.user.broker.BrokerCreateDTO;
//import learning.assignment_insurance.dto.user.broker.BrokerSearchDTO;
//import learning.assignment_insurance.dto.user.broker.BrokerUpdateDTO;
//import learning.assignment_insurance.dto.user.broker.BrokerViewDTO;
import learning.assignment_insurance.generated.api.BrokerManagementApi;
import learning.assignment_insurance.generated.model.*;
import learning.assignment_insurance.service.user.broker.BrokerSearchServiceImpl;
import learning.assignment_insurance.service.user.broker.BrokerService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@PreAuthorize("hasRole('ADMIN')")
public class BrokerManagementController implements BrokerManagementApi {

    private final BrokerService brokerService;
    private final BrokerSearchServiceImpl brokerSearchService;

    public BrokerManagementController(BrokerService brokerService, BrokerSearchServiceImpl brokerSearchService) {
        this.brokerService = brokerService;
        this.brokerSearchService = brokerSearchService;
    }

    @Override
    public ResponseEntity<BrokerViewDTO> createBroker(BrokerCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(brokerService.createBroker(dto));
    }

    @Override
    public ResponseEntity<BrokerViewDTO> updateBroker(Long brokerId, BrokerUpdateDTO dto) {
        return ResponseEntity.ok(brokerService.updateBroker(brokerId, dto));
    }

    @Override
    public ResponseEntity<BrokerViewDTO> setBrokerActive(Long brokerId,Boolean active) {
        return ResponseEntity.ok(brokerService.setBrokerStatus(brokerId, active));
    }

    @Override
    public ResponseEntity<BrokerViewDTO> getBrokerById(Long brokerId) {
        return ResponseEntity.ok(brokerService.getBrokerView(brokerId));
    }

    @Override
    public ResponseEntity<BrokerViewDTOPage> searchBrokers(Integer page,Integer size,String sort,BrokerSearchDTO dto) {
        var result = brokerSearchService.search(dto, page, size, sort);
        return ResponseEntity.ok(brokerSearchService.toView(result));
    }
}
