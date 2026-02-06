package learning.assignment_insurance.service.policy;

import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.model.entity.Policy;
import learning.assignment_insurance.service.policy.premium.PremiumCalculationServiceImpl;
import learning.assignment_insurance.service.policy.premium.strategies.PremiumAdjustmentStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PremiumCalculationServiceImplTest {

    private Policy policy;
    private LocalDate asOf;

    @BeforeEach
    void setupCommon() {
        policy = new Policy();
        policy.setBasePremium(new BigDecimal("100.00"));
        policy.setBuilding(new Building());

        asOf = LocalDate.of(2026, 2, 6);
    }

    @Test
    void noStrategies_finalEqualsBase() {
        PremiumCalculationServiceImpl service = new PremiumCalculationServiceImpl(List.of());

        BigDecimal result = service.calculateFinalPremium(policy, asOf);

        assertEquals(new BigDecimal("100.00"), result);
    }

    @Test
    void multipleStrategies_formulaCorrect() {
        // base 100, sum adjustments = 0.10 + 0.05 - 0.02 = 0.13 => final 113.00
        PremiumAdjustmentStrategy s1 = mock(PremiumAdjustmentStrategy.class);
        PremiumAdjustmentStrategy s2 = mock(PremiumAdjustmentStrategy.class);
        PremiumAdjustmentStrategy s3 = mock(PremiumAdjustmentStrategy.class);

        when(s1.order()).thenReturn(10);
        when(s2.order()).thenReturn(20);
        when(s3.order()).thenReturn(30);

        when(s1.getAdjustment(policy, asOf)).thenReturn(new BigDecimal("0.10"));
        when(s2.getAdjustment(policy, asOf)).thenReturn(new BigDecimal("0.05"));
        when(s3.getAdjustment(policy, asOf)).thenReturn(new BigDecimal("-0.02"));

        PremiumCalculationServiceImpl service = new PremiumCalculationServiceImpl(List.of(s3, s1, s2));

        BigDecimal result = service.calculateFinalPremium(policy, asOf);

        assertEquals(new BigDecimal("113.00"), result);
    }

    @Test
    void ignoresNullAdjustments() {
        PremiumAdjustmentStrategy s1 = mock(PremiumAdjustmentStrategy.class);
        PremiumAdjustmentStrategy s2 = mock(PremiumAdjustmentStrategy.class);

        when(s1.order()).thenReturn(10);
        when(s2.order()).thenReturn(20);

        when(s1.getAdjustment(policy, asOf)).thenReturn(null);
        when(s2.getAdjustment(policy, asOf)).thenReturn(new BigDecimal("0.10"));

        PremiumCalculationServiceImpl service = new PremiumCalculationServiceImpl(List.of(s1, s2));

        BigDecimal result = service.calculateFinalPremium(policy, asOf);

        assertEquals(new BigDecimal("110.00"), result);
    }

    @Test
    void validation_policyNull_throws() {
        PremiumCalculationServiceImpl service = new PremiumCalculationServiceImpl(List.of());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.calculateFinalPremium(null, asOf));
        assertTrue(ex.getMessage().toLowerCase().contains("policy"));
    }

    @Test
    void validation_asOfNull_throws() {
        PremiumCalculationServiceImpl service = new PremiumCalculationServiceImpl(List.of());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.calculateFinalPremium(policy, null));
        assertTrue(ex.getMessage().toLowerCase().contains("asofdate") || ex.getMessage().toLowerCase().contains("asof"));
    }

    @Test
    void validation_basePremiumNull_throws() {
        PremiumCalculationServiceImpl service = new PremiumCalculationServiceImpl(List.of());
        Policy p = new Policy();
        p.setBuilding(new Building()); // basePremium null

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.calculateFinalPremium(p, asOf));
        assertTrue(ex.getMessage().toLowerCase().contains("basepremium"));
    }

    @Test
    void validation_buildingNull_throws() {
        PremiumCalculationServiceImpl service = new PremiumCalculationServiceImpl(List.of());
        Policy p = new Policy();
        p.setBasePremium(new BigDecimal("10.00")); // building null

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.calculateFinalPremium(p, asOf));
        assertTrue(ex.getMessage().toLowerCase().contains("building"));
    }

    @Test
    void recalculatePolicyPremium_setsFinalPremium() {
        PremiumAdjustmentStrategy s = mock(PremiumAdjustmentStrategy.class);
//        when(s.order()).thenReturn(10);
        when(s.getAdjustment(any(Policy.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("0.10"));

        PremiumCalculationServiceImpl service = new PremiumCalculationServiceImpl(List.of(s));

        assertNull(policy.getFinalPremium());
        service.recalculatePolicyPremium(policy, asOf);
        assertEquals(new BigDecimal("110.00"), policy.getFinalPremium());
    }
}