INSERT INTO sys_user(id,username,password_hash,nickname,email,role,status,study_stage,daily_available_minutes) VALUES
(1,'demo','$2a$10$abcdefghijklmnopqrstuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuu','演示同学','demo@smartstudy.local','USER','ENABLED','本科三年级',180),
(2,'admin','$2a$10$abcdefghijklmnopqrstuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuu','系统管理员','admin@smartstudy.local','ADMIN','ENABLED','管理员',60);

INSERT INTO subject(id,user_id,name,category,target_level,current_level,weakness_level,color_tag,sort_order) VALUES
(1,1,'高等数学','数学',5,3,5,'#5470C6',1),(2,1,'英语','语言',5,3,4,'#91CC75',2),
(3,1,'数据结构','计算机',5,4,3,'#FAC858',3),(4,1,'计算机组成原理','计算机',4,2,5,'#EE6666',4);

INSERT INTO learning_goal(id,user_id,title,description,goal_type,target_date,daily_minutes,status,progress) VALUES
(1,1,'2027考研复习','数学、英语与专业课系统复习','POSTGRADUATE_EXAM',DATE_ADD(CURRENT_DATE,INTERVAL 180 DAY),180,'ACTIVE',42.50),
(2,1,'英语六级强化','提高听力、阅读和写作正确率','CET',DATE_ADD(CURRENT_DATE,INTERVAL 80 DAY),60,'ACTIVE',35.00);
INSERT INTO goal_subject(goal_id,subject_id,weight) VALUES (1,1,1.4),(1,2,1.0),(1,3,1.0),(1,4,1.3),(2,2,1.0);

INSERT INTO learning_plan(id,user_id,goal_id,name,plan_type,start_date,end_date,total_days,daily_minutes,status) VALUES
(1,1,1,'2027考研动态复习计划','POSTGRADUATE_EXAM',DATE_SUB(CURRENT_DATE,INTERVAL 30 DAY),DATE_ADD(CURRENT_DATE,INTERVAL 180 DAY),211,180,'ACTIVE');
INSERT INTO plan_stage(id,plan_id,name,description,stage_order,start_date,end_date,target_percentage) VALUES
(1,1,'基础阶段','夯实概念与基础题型',1,DATE_SUB(CURRENT_DATE,INTERVAL 30 DAY),DATE_ADD(CURRENT_DATE,INTERVAL 50 DAY),35),
(2,1,'强化阶段','专题训练与错题复盘',2,DATE_ADD(CURRENT_DATE,INTERVAL 51 DAY),DATE_ADD(CURRENT_DATE,INTERVAL 110 DAY),65),
(3,1,'真题阶段','历年真题与限时训练',3,DATE_ADD(CURRENT_DATE,INTERVAL 111 DAY),DATE_ADD(CURRENT_DATE,INTERVAL 155 DAY),85),
(4,1,'冲刺阶段','查漏补缺与模拟考试',4,DATE_ADD(CURRENT_DATE,INTERVAL 156 DAY),DATE_ADD(CURRENT_DATE,INTERVAL 180 DAY),100);

INSERT INTO study_task(id,user_id,goal_id,plan_id,stage_id,subject_id,title,task_type,priority,status,planned_date,deadline,estimated_minutes,actual_minutes,completion_quality,accuracy_rate,completed_at) VALUES
(1,1,1,1,1,1,'极限与连续专项练习','DAILY','HIGH','COMPLETED',CURRENT_DATE,DATE_ADD(CURRENT_DATE,INTERVAL 1 DAY),70,75,4,78,NOW()),
(2,1,1,1,1,2,'考研英语阅读两篇','DAILY','MEDIUM','TODO',CURRENT_DATE,DATE_ADD(CURRENT_DATE,INTERVAL 1 DAY),45,0,NULL,NULL,NULL),
(3,1,1,1,1,4,'计算机组成原理存储器复习','REVIEW','HIGH','IN_PROGRESS',CURRENT_DATE,DATE_ADD(CURRENT_DATE,INTERVAL 2 DAY),55,0,NULL,NULL,NULL),
(4,1,1,1,1,3,'数据结构树与图错题复盘','REVIEW','MEDIUM','OVERDUE',DATE_SUB(CURRENT_DATE,INTERVAL 3 DAY),DATE_SUB(NOW(),INTERVAL 1 DAY),60,0,NULL,NULL,NULL),
(5,1,1,1,1,1,'高数周测模拟','EXAM','URGENT','TODO',DATE_ADD(CURRENT_DATE,INTERVAL 2 DAY),DATE_ADD(NOW(),INTERVAL 3 DAY),120,0,NULL,NULL,NULL),
(6,1,1,1,1,2,'英语单词复习','DAILY','LOW','COMPLETED',DATE_SUB(CURRENT_DATE,INTERVAL 1 DAY),CURRENT_DATE,30,28,5,88,DATE_SUB(NOW(),INTERVAL 1 DAY));

INSERT INTO study_record(user_id,task_id,subject_id,study_date,start_time,end_time,duration_minutes,accuracy_rate,concentration_score,difficulty_score,note) VALUES
(1,1,1,CURRENT_DATE,'08:00:00','09:15:00',75,78,4,4,'极限题型仍需巩固'),
(1,6,2,DATE_SUB(CURRENT_DATE,INTERVAL 1 DAY),'19:00:00','19:28:00',28,88,5,2,'单词复习'),
(1,NULL,3,DATE_SUB(CURRENT_DATE,INTERVAL 2 DAY),'14:00:00','15:20:00',80,82,4,3,'图论专题'),
(1,NULL,4,DATE_SUB(CURRENT_DATE,INTERVAL 3 DAY),'20:00:00','21:10:00',70,61,3,5,'存储系统'),
(1,NULL,1,DATE_SUB(CURRENT_DATE,INTERVAL 4 DAY),'09:00:00','10:30:00',90,74,4,4,'积分练习'),
(1,NULL,2,DATE_SUB(CURRENT_DATE,INTERVAL 5 DAY),'19:00:00','19:45:00',45,79,4,3,'阅读训练'),
(1,NULL,3,DATE_SUB(CURRENT_DATE,INTERVAL 6 DAY),'15:00:00','16:00:00',60,86,5,3,'排序算法'),
(1,NULL,1,DATE_SUB(CURRENT_DATE,INTERVAL 8 DAY),'09:00:00','12:20:00',200,70,2,5,'长时间模拟训练');

INSERT INTO recommendation(user_id,goal_id,strategy_code,recommendation_type,title,content,reason,priority,status,expires_at) VALUES
(1,1,'STUDY_BALANCE','TIME_ALLOCATION','增加计算机组成原理学习时间','建议未来七天每天增加20分钟基础复习。','该学科薄弱度高，但近期学习占比较低。','HIGH','UNREAD',DATE_ADD(NOW(),INTERVAL 7 DAY)),
(1,1,'FATIGUE','HEALTH','拆分长时间学习','单次学习控制在90分钟内，并安排10分钟休息。','检测到一次连续学习超过180分钟。','MEDIUM','READ',DATE_ADD(NOW(),INTERVAL 7 DAY));
INSERT INTO notification(user_id,type,title,content,related_type,related_id,status) VALUES
(1,'PLAN_GENERATED','计划生成成功','考研动态复习计划已生成，共4个阶段。','PLAN',1,'READ'),
(1,'TASK_DUE','任务即将截止','高数周测模拟将在三天内截止。','TASK',5,'UNREAD'),
(1,'RECOMMENDATION','生成新的学习建议','建议增加计算机组成原理学习时间。','RECOMMENDATION',1,'UNREAD');

INSERT INTO system_config(config_key,config_value,value_type,description) VALUES
('recommendation.completion-rate-threshold','0.60','DECIMAL','最近七天完成率阈值'),
('recommendation.balance-gap-threshold','0.15','DECIMAL','薄弱学科学习占比差阈值'),
('recommendation.overdue-count-threshold','3','INTEGER','延期压力任务数阈值'),
('recommendation.deadline-days','30','INTEGER','截止日期压力天数'),
('recommendation.fatigue-minutes','180','INTEGER','单次疲劳学习分钟数'),
('recommendation.accuracy-threshold','0.65','DECIMAL','近期正确率阈值');
