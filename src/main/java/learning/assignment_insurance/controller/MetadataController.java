package learning.assignment_insurance.controller;

import jakarta.validation.Valid;
import learning.assignment_insurance.dto.metadata.currency.CurrencyCreateDTO;
import learning.assignment_insurance.dto.metadata.currency.CurrencyUpdateDTO;
import learning.assignment_insurance.dto.metadata.currency.CurrencyViewDTO;
import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationCreateDTO;
import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationUpdateDTO;
import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationViewDTO;
import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationCreateDTO;
import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationUpdateDTO;
import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationViewDTO;
import learning.assignment_insurance.service.metadata.currency.CurrencyService;
import learning.assignment_insurance.service.metadata.fee.FeeConfigurationService;
import learning.assignment_insurance.service.metadata.riskFactor.RiskFactorConfigurationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@PreAuthorize("hasRole('ADMIN')")
public class MetadataController {

    private final CurrencyService currencyService;
    private final FeeConfigurationService feeConfigurationService;
    private final RiskFactorConfigurationService riskFactorConfigurationService;

    public MetadataController(CurrencyService currencyService,
                              FeeConfigurationService feeConfigurationService,
                              RiskFactorConfigurationService riskFactorConfigurationService) {
        this.currencyService = currencyService;
        this.feeConfigurationService = feeConfigurationService;
        this.riskFactorConfigurationService = riskFactorConfigurationService;
    }

    // ---------- CURRENCIES ----------

    @GetMapping("/listCurrencies")
    public ResponseEntity<List<CurrencyViewDTO>> listCurrencies() {
        return ResponseEntity.ok(currencyService.listAll());
    }

    @GetMapping("/getCurrencyById")
    public ResponseEntity<CurrencyViewDTO> getCurrencyById(@RequestParam("id") Long id) {
        return ResponseEntity.ok(currencyService.getCurrencyView(id));
    }

    @PostMapping("/createCurrency")
    public ResponseEntity<CurrencyViewDTO> createCurrency(@Valid @RequestBody CurrencyCreateDTO dto) {
        return ResponseEntity.ok(currencyService.create(dto));
    }

    @PatchMapping("/updateCurrency")
    public ResponseEntity<CurrencyViewDTO> updateCurrency(@RequestParam("id") Long id,
                                                          @Valid @RequestBody CurrencyUpdateDTO dto) {
        return ResponseEntity.ok(currencyService.update(id, dto));
    }

    @PatchMapping("/setCurrencyActive")
    public ResponseEntity<CurrencyViewDTO> setCurrencyActive(@RequestParam("id") Long id,
                                                             @RequestParam("active") boolean active) {
        return ResponseEntity.ok(currencyService.setActive(id, active));
    }

    // ---------- FEES ----------

    @GetMapping("/listFeeConfigurations")
    public ResponseEntity<List<FeeConfigurationViewDTO>> listFeeConfigurations() {
        return ResponseEntity.ok(feeConfigurationService.listAll());
    }

    @GetMapping("/getFeeConfigurationById")
    public ResponseEntity<FeeConfigurationViewDTO> getFeeConfigurationById(@RequestParam("id") Long id) {
        return ResponseEntity.ok(feeConfigurationService.getConfigurationView(id));
    }

    @PostMapping("/createFeeConfiguration")
    public ResponseEntity<FeeConfigurationViewDTO> createFeeConfiguration(@Valid @RequestBody FeeConfigurationCreateDTO dto) {
        return ResponseEntity.ok(feeConfigurationService.create(dto));
    }

    @PatchMapping("/updateFeeConfiguration")
    public ResponseEntity<FeeConfigurationViewDTO> updateFeeConfiguration(@RequestParam("id") Long id,
                                                                          @Valid @RequestBody FeeConfigurationUpdateDTO dto) {
        return ResponseEntity.ok(feeConfigurationService.update(id, dto));
    }

    @PatchMapping("/setFeeConfigurationActive")
    public ResponseEntity<FeeConfigurationViewDTO> setFeeConfigurationActive(@RequestParam("id") Long id,
                                                                             @RequestParam("active") boolean active) {
        return ResponseEntity.ok(feeConfigurationService.setActive(id, active));
    }

    // ---------- RISK FACTORS ----------

    @GetMapping("/listRiskFactors")
    public ResponseEntity<List<RiskFactorConfigurationViewDTO>> listRiskFactors() {
        return ResponseEntity.ok(riskFactorConfigurationService.listAll());
    }

    @GetMapping("/getRiskFactorById")
    public ResponseEntity<RiskFactorConfigurationViewDTO> getRiskFactorById(@RequestParam("id") Long id) {
        return ResponseEntity.ok(riskFactorConfigurationService.getConfigurationView(id));
    }

    @PostMapping("/createRiskFactor")
    public ResponseEntity<RiskFactorConfigurationViewDTO> createRiskFactor(@Valid @RequestBody RiskFactorConfigurationCreateDTO dto) {
        return ResponseEntity.ok(riskFactorConfigurationService.create(dto));
    }

    @PatchMapping("/updateRiskFactor")
    public ResponseEntity<RiskFactorConfigurationViewDTO> updateRiskFactor(@RequestParam("id") Long id,
                                                                           @Valid @RequestBody RiskFactorConfigurationUpdateDTO dto) {
        return ResponseEntity.ok(riskFactorConfigurationService.update(id, dto));
    }

    @PatchMapping("/setRiskFactorActive")
    public ResponseEntity<RiskFactorConfigurationViewDTO> setRiskFactorActive(@RequestParam("id") Long id,
                                                                              @RequestParam("active") boolean active) {
        return ResponseEntity.ok(riskFactorConfigurationService.setActive(id, active));
    }
}
