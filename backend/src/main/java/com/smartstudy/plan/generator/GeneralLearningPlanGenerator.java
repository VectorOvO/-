package com.smartstudy.plan.generator;

import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class GeneralLearningPlanGenerator extends AbstractLearningPlanGenerator {
    public String type() {
        return "GENERAL";
    }

    protected List<StageSeed> buildStages(long d) {
        return fitShort(d, List.of(new StageSeed("入门阶段", "建立知识框架", .40, 40),
                new StageSeed("实践强化阶段", "练习并形成反馈", .40, 80), new StageSeed("总结复习阶段", "复盘并完成输出", .20, 100)));
    }
}
