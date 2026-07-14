package com.smartstudy.plan.generator;

import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class PostgraduateExamPlanGenerator extends AbstractLearningPlanGenerator {
    public String type() {
        return "POSTGRADUATE_EXAM";
    }

    protected List<StageSeed> buildStages(long d) {
        return fitShort(d,
                List.of(new StageSeed("基础阶段", "概念学习和基础题型", .35, 35), new StageSeed("强化阶段", "专题训练和错题复盘", .30, 65),
                        new StageSeed("真题阶段", "历年真题限时训练", .22, 85), new StageSeed("冲刺阶段", "查漏补缺和模拟考试", .13, 100)));
    }
}
