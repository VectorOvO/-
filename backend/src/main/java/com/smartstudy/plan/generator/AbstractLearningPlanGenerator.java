package com.smartstudy.plan.generator;

import com.smartstudy.common.exception.BusinessException;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

public abstract class AbstractLearningPlanGenerator {
    public final PlanBlueprint generate(PlanGenerationContext c) {
        validateRequest(c);
        long days = calculateDateRange(c);
        List<StageSeed> seeds = buildStages(days);
        Map<Long, Integer> minutes = allocateSubjectMinutes(c);
        List<PlanBlueprint.StageSpec> stages = new ArrayList<>();
        LocalDate cursor = c.startDate();
        for (int i = 0; i < seeds.size(); i++) {
            StageSeed seed = seeds.get(i);
            int stageDays = i == seeds.size() - 1 ? (int) (ChronoUnit.DAYS.between(cursor, c.targetDate()) + 1)
                    : Math.max(1, (int) Math.round(days * seed.ratio()));
            LocalDate end = i == seeds.size() - 1 ? c.targetDate() : cursor.plusDays(stageDays - 1);
            if (end.isAfter(c.targetDate()))
                end = c.targetDate();
            List<PlanBlueprint.TaskSpec> tasks = generateStageTasks(c, seed, cursor, end, minutes);
            stages.add(new PlanBlueprint.StageSpec(seed.name(), seed.description(), i + 1, cursor, end, seed.target(),
                    tasks));
            cursor = end.plusDays(1);
            if (cursor.isAfter(c.targetDate()))
                break;
        }
        postProcess(stages);
        return new PlanBlueprint(c.goal().getTitle() + "智能学习计划", type(), c.startDate(), c.targetDate(), (int) days,
                c.dailyMinutes(), stages, buildSummary(stages));
    }

    protected void validateRequest(PlanGenerationContext c) {
        if (c.targetDate() == null || !c.targetDate().isAfter(c.startDate()))
            throw new BusinessException("目标日期必须晚于今天");
        if (c.dailyMinutes() < 10)
            throw new BusinessException("每日学习时间不能少于10分钟");
        if (c.subjects() == null || c.subjects().isEmpty())
            throw new BusinessException("至少关联一个学科");
        if (c.subjects().stream().anyMatch(x -> x.weight() == null || x.weight().signum() <= 0))
            throw new BusinessException("学科权重必须大于0");
    }

    protected long calculateDateRange(PlanGenerationContext c) {
        return ChronoUnit.DAYS.between(c.startDate(), c.targetDate()) + 1;
    }

    protected abstract List<StageSeed> buildStages(long days);

    public abstract String type();

    protected Map<Long, Integer> allocateSubjectMinutes(PlanGenerationContext c) {
        double total = c.subjects().stream()
                .mapToDouble(x -> x.weight().doubleValue() * (1 + x.subject().getWeaknessLevel() * 0.15)).sum();
        Map<Long, Integer> m = new LinkedHashMap<>();
        for (var x : c.subjects()) {
            int value = Math.max(10, (int) Math.round(c.dailyMinutes()
                    * (x.weight().doubleValue() * (1 + x.subject().getWeaknessLevel() * 0.15)) / total));
            m.put(x.subject().getId(), value);
        }
        return m;
    }

    protected List<PlanBlueprint.TaskSpec> generateStageTasks(PlanGenerationContext c, StageSeed seed, LocalDate start,
            LocalDate end, Map<Long, Integer> minutes) {
        List<PlanBlueprint.TaskSpec> list = new ArrayList<>();
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        for (var ws : c.subjects()) {
            for (int offset = 0; offset < days; offset += 7) {
                LocalDate date = start.plusDays(offset);
                if (date.isAfter(end))
                    break;
                String taskType = seed.name().contains("真题") || seed.name().contains("模拟") ? "EXAM"
                        : seed.name().contains("强化") || seed.name().contains("复习") ? "REVIEW" : "DAILY";
                list.add(new PlanBlueprint.TaskSpec(ws.subject().getId(), seed.name() + "｜" + ws.subject().getName(),
                        taskType, "EXAM".equals(taskType) ? "HIGH" : "MEDIUM", date,
                        Math.max(10, minutes.get(ws.subject().getId()))));
            }
        }
        return list;
    }

    protected void postProcess(List<PlanBlueprint.StageSpec> stages) {
        if (stages.isEmpty())
            throw new BusinessException("剩余天数过短，无法生成有效阶段");
    }

    protected String buildSummary(List<PlanBlueprint.StageSpec> stages) {
        int tasks = stages.stream().mapToInt(x -> x.tasks().size()).sum();
        return "已生成" + stages.size() + "个阶段、" + tasks + "个基础任务，时间分配已结合学科权重与薄弱度。";
    }

    protected List<StageSeed> fitShort(long days, List<StageSeed> normal) {
        if (days >= 28)
            return normal;
        if (days < 7)
            return List.of(new StageSeed("冲刺阶段", "聚焦核心知识与高频错题", 1, 100));
        return List.of(new StageSeed("快速基础阶段", "快速梳理核心知识", 0.45, 45), new StageSeed("强化冲刺阶段", "练习、纠错与模拟", 0.55, 100));
    }

    protected record StageSeed(String name, String description, double ratio, double target) {
    }
}
