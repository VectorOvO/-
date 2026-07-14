package com.smartstudy.plan.generator;

import static org.assertj.core.api.Assertions.*;

import com.smartstudy.common.exception.BusinessException;
import com.smartstudy.goal.entity.LearningGoal;
import com.smartstudy.subject.entity.Subject;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlanGeneratorTest {
    private PlanGenerationContext context(LocalDate target) {
        LearningGoal goal = new LearningGoal();
        goal.setTitle("考研");
        goal.setGoalType("POSTGRADUATE_EXAM");
        Subject subject = new Subject();
        subject.setId(1L);
        subject.setName("数学");
        subject.setWeaknessLevel(5);
        return new PlanGenerationContext(goal, LocalDate.now(), target, 120,
                List.of(new PlanGenerationContext.WeightedSubject(subject, BigDecimal.ONE)));
    }

    @Test
    void factorySelectsCorrectTemplateGenerator() {
        var pg = new PostgraduateExamPlanGenerator();
        var factory = new PlanGeneratorFactory(
                List.of(pg, new CetPlanGenerator(), new CourseExamPlanGenerator(), new GeneralLearningPlanGenerator()));
        assertThat(factory.get("POSTGRADUATE_EXAM")).isSameAs(pg);
        assertThat(pg.generate(context(LocalDate.now().plusDays(90))).stages()).isNotEmpty();
    }

    @Test
    void rejectsPastTargetDate() {
        assertThatThrownBy(() -> new PostgraduateExamPlanGenerator().generate(context(LocalDate.now().minusDays(1))))
                .isInstanceOf(BusinessException.class);
    }
}
