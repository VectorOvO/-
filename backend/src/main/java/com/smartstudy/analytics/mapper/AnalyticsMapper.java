package com.smartstudy.analytics.mapper;

import java.util.*;
import org.apache.ibatis.annotations.*;

public interface AnalyticsMapper {
    @Select("SELECT DATE_FORMAT(study_date,'%Y-%m-%d') label, SUM(duration_minutes) value FROM study_record WHERE user_id=#{uid} AND study_date >= DATE_SUB(CURRENT_DATE, INTERVAL #{days} DAY) GROUP BY study_date ORDER BY study_date")
    List<Map<String, Object>> studyTrend(@Param("uid") Long uid, @Param("days") int days);

    @Select("SELECT s.name label, SUM(r.duration_minutes) value FROM study_record r JOIN subject s ON s.id=r.subject_id WHERE r.user_id=#{uid} AND r.study_date>=DATE_SUB(CURRENT_DATE,INTERVAL 30 DAY) GROUP BY s.id,s.name ORDER BY value DESC")
    List<Map<String, Object>> subjectDistribution(Long uid);

    @Select("SELECT status label, COUNT(*) value FROM study_task WHERE user_id=#{uid} GROUP BY status")
    List<Map<String, Object>> taskDistribution(Long uid);

    @Select("SELECT YEARWEEK(planned_date,1) week, ROUND(SUM(status='COMPLETED')*100.0/COUNT(*),2) value FROM study_task WHERE user_id=#{uid} AND planned_date>=DATE_SUB(CURRENT_DATE,INTERVAL 8 WEEK) AND status<>'CANCELLED' GROUP BY YEARWEEK(planned_date,1) ORDER BY week")
    List<Map<String, Object>> weeklyCompletion(Long uid);

    @Select("SELECT s.id,s.name,s.weakness_level weaknessLevel,COALESCE(SUM(r.duration_minutes),0) minutes,ROUND(AVG(r.accuracy_rate),2) accuracy FROM subject s LEFT JOIN study_record r ON r.subject_id=s.id AND r.study_date>=DATE_SUB(CURRENT_DATE,INTERVAL 30 DAY) WHERE s.user_id=#{uid} GROUP BY s.id,s.name,s.weakness_level ORDER BY minutes DESC")
    List<Map<String, Object>> subjectRanking(Long uid);
}
