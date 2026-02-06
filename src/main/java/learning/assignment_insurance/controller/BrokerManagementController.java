package learning.assignment_insurance.controller;

import jakarta.validation.Valid;
import learning.assignment_insurance.dto.user.broker.BrokerCreateDTO;
import learning.assignment_insurance.dto.user.broker.BrokerSearchDTO;
import learning.assignment_insurance.dto.user.broker.BrokerUpdateDTO;
import learning.assignment_insurance.dto.user.broker.BrokerViewDTO;
import learning.assignment_insurance.service.user.broker.BrokerSearchServiceImpl;
import learning.assignment_insurance.service.user.broker.BrokerService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@PreAuthorize("hasRole('ADMIN')")
public class BrokerManagementController {

    private final BrokerService brokerService;
    private final BrokerSearchServiceImpl brokerSearchService;

    public BrokerManagementController(BrokerService brokerService, BrokerSearchServiceImpl brokerSearchService) {
        this.brokerService = brokerService;
        this.brokerSearchService = brokerSearchService;
    }

    @PostMapping("/createBroker")
    public ResponseEntity<BrokerViewDTO> createBroker(@Valid @RequestBody BrokerCreateDTO dto) {
        return ResponseEntity.ok(brokerService.createBroker(dto));
    }

    @PatchMapping("/updateBroker")
    public ResponseEntity<BrokerViewDTO> updateBroker(@RequestParam("id") Long brokerId,
                                                      @Valid @RequestBody BrokerUpdateDTO dto) {
        return ResponseEntity.ok(brokerService.updateBroker(brokerId, dto));
    }

    @PatchMapping("/setBrokerActive")
    public ResponseEntity<BrokerViewDTO> setBrokerActive(@RequestParam("id") Long brokerId,
                                                         @RequestParam("active") boolean active) {
        return ResponseEntity.ok(brokerService.setBrokerStatus(brokerId, active));
    }

    @GetMapping("/getBrokerById")
    public ResponseEntity<BrokerViewDTO> getBrokerById(@RequestParam("id") Long brokerId) {
        return ResponseEntity.ok(brokerService.getBrokerView(brokerId));
    }

    @PostMapping("/searchBrokers")
    public Page<BrokerViewDTO> searchBrokers(@Valid @RequestBody(required = false) BrokerSearchDTO dto,
                                             @RequestParam(defaultValue = "0") Integer page,
                                             @RequestParam(defaultValue = "20") Integer size,
                                             @RequestParam(defaultValue = "[]") String sort) {
        return brokerSearchService.search(dto, page, size, sort);
    }
}
