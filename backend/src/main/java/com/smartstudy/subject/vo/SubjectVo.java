package com.smartstudy.subject.vo;

import com.smartstudy.subject.entity.Subject;

public record SubjectVo(Long id, String name, String category, Integer targetLevel, Integer currentLevel,
        Integer weaknessLevel, String colorTag, Integer sortOrder) {
    public static SubjectVo from(Subject s) {
        return new SubjectVo(s.getId(), s.getName(), s.getCategory(), s.getTargetLevel(), s.getCurrentLevel(),
                s.getWeaknessLevel(), s.getColorTag(), s.getSortOrder());
    }
}
