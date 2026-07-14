package com.smartstudy.plan.generator;

import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class CourseExamPlanGenerator extends AbstractLearningPlanGenerator {
    public String type() {
        return "COURSE_EXAM";
    }

    protected List<StageSeed> buildStages(long d) {
        return fitShort(d, List.of(new StageSeed("知识梳理阶段", "按章节梳理课程知识", .45, 45),
                new StageSeed("强化练习阶段", "习题训练与错题订正", .35, 80), new StageSeed("模拟冲刺阶段", "模拟考试和重点回顾", .20, 100)));
    }
}
