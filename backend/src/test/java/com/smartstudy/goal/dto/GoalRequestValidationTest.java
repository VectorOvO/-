package com.smartstudy.goal.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class GoalRequestValidationTest {
    @Test
    void pastTargetDateIsRejected() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var request = new GoalRequest("课程复习", "测试日期约束", "COURSE_EXAM", LocalDate.now().minusDays(1), 60,
                    List.of(new GoalRequest.SubjectWeight(1L, BigDecimal.ONE)));
            assertThat(factory.getValidator().validate(request))
                    .anyMatch(violation -> violation.getPropertyPath().toString().equals("targetDate"));
        }
    }
}
