package com.smartstudy.plan.generator;

import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class CetPlanGenerator extends AbstractLearningPlanGenerator {
    public String type() {
        return "CET";
    }

    protected List<StageSeed> buildStages(long d) {
        return fitShort(d, List.of(new StageSeed("词汇基础阶段", "高频词汇和语法基础", .35, 35),
                new StageSeed("听读强化阶段", "听力与阅读专项训练", .40, 75), new StageSeed("真题冲刺阶段", "真题套卷和写作模板", .25, 100)));
    }
}
