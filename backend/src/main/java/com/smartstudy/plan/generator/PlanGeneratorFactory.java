package com.smartstudy.plan.generator;

import com.smartstudy.common.exception.BusinessException;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class PlanGeneratorFactory {
    private final Map<String, AbstractLearningPlanGenerator> map = new HashMap<>();

    public PlanGeneratorFactory(List<AbstractLearningPlanGenerator> list) {
        list.forEach(x -> map.put(x.type(), x));
    }

    public AbstractLearningPlanGenerator get(String type) {
        var g = map.get(type);
        if (g == null)
            throw new BusinessException("不支持的目标类型");
        return g;
    }
}
