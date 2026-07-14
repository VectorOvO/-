package com.smartstudy.record.vo;

import com.smartstudy.record.entity.StudyRecord;
import java.math.BigDecimal;
import java.time.*;

public record StudyRecordVo(Long id, Long taskId, Long subjectId, LocalDate studyDate, LocalTime startTime,
        LocalTime endTime, Integer durationMinutes, BigDecimal accuracyRate, Integer concentrationScore,
        Integer difficultyScore, String note) {
    public static StudyRecordVo from(StudyRecord r) {
        return new StudyRecordVo(r.getId(), r.getTaskId(), r.getSubjectId(), r.getStudyDate(), r.getStartTime(),
                r.getEndTime(), r.getDurationMinutes(), r.getAccuracyRate(), r.getConcentrationScore(),
                r.getDifficultyScore(), r.getNote());
    }
}
