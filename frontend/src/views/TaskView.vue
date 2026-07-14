<script setup lang="ts">
import { onMounted, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { api } from "../api/http";
import { ElMessage, ElMessageBox } from "element-plus";
import type { PageData, Subject, Task } from "../types";
import {
  taskPriorityOptions,
  taskStatusOptions,
  taskTypeOptions,
  zhLabel,
} from "../utils/labels";

const router = useRouter();
const props = defineProps<{ todayOnly?: boolean }>();
const list = ref<Task[]>([]),
  subjects = ref<Subject[]>([]),
  total = ref(0),
  page = ref(1);
const dialog = ref(false),
  completeDialog = ref(false),
  editing = ref<number>(),
  completing = ref<Task>();
const filters = reactive({
  status: "",
  priority: "",
  subjectId: undefined as number | undefined,
});
const form = reactive({
  goalId: undefined as number | undefined,
  planId: undefined as number | undefined,
  stageId: undefined as number | undefined,
  subjectId: undefined as number | undefined,
  title: "",
  description: "",
  taskType: "DAILY",
  priority: "MEDIUM",
  plannedDate: new Date().toISOString().slice(0, 10),
  deadline: "",
  estimatedMinutes: 45,
});
const feedback = reactive({
  actualMinutes: 45,
  completionQuality: 4,
  accuracyRate: 80,
  difficultyScore: 3,
  note: "",
});

async function load() {
  if (props.todayOnly) {
    list.value = await api({ url: "/tasks/today" });
    total.value = list.value.length;
  } else {
    const data = await api<PageData<Task>>({
      url: "/tasks",
      params: { page: page.value, size: 10, ...filters },
    });
    list.value = data.records;
    total.value = data.total;
  }
}
function open(task?: Task) {
  editing.value = task?.id;
  Object.assign(
    form,
    task
      ? { ...task, deadline: task.deadline?.slice(0, 16) }
      : {
          goalId: undefined,
          planId: undefined,
          stageId: undefined,
          subjectId: undefined,
          title: "",
          description: "",
          taskType: "DAILY",
          priority: "MEDIUM",
          plannedDate: new Date().toISOString().slice(0, 10),
          deadline: "",
          estimatedMinutes: 45,
        },
  );
  dialog.value = true;
}
async function save() {
  await api({
    url: editing.value ? `/tasks/${editing.value}` : "/tasks",
    method: editing.value ? "PUT" : "POST",
    data: { ...form, deadline: form.deadline || null },
  });
  ElMessage.success("任务已保存");
  dialog.value = false;
  load();
}
async function action(task: Task, actionName: string) {
  if (actionName === "start") return router.push(`/focus/${task.id}`);
  if (actionName === "complete") {
    completing.value = task;
    feedback.actualMinutes = task.estimatedMinutes;
    completeDialog.value = true;
    return;
  }
  await api({ url: `/tasks/${task.id}/${actionName}`, method: "POST" });
  load();
}
async function complete() {
  if (!completing.value) return;
  await api({
    url: `/tasks/${completing.value.id}/complete`,
    method: "POST",
    data: feedback,
  });
  ElMessage.success("任务完成，学习记录、目标进度和通知已同步更新");
  completeDialog.value = false;
  load();
}
async function remove(id: number) {
  await ElMessageBox.confirm("确定删除该任务？", "删除确认", {
    type: "warning",
  });
  await api({ url: `/tasks/${id}`, method: "DELETE" });
  load();
}
watch(filters, () => {
  page.value = 1;
  load();
});
onMounted(async () => {
  subjects.value = await api({ url: "/subjects" });
  load();
});
</script>

<template>
  <div>
    <div class="page-title">
      <div>
        <h1>{{ todayOnly ? "今日任务" : "任务中心" }}</h1>
        <p>创建、筛选、专注执行和完成反馈集中在这里</p>
      </div>
      <div>
        <el-button v-if="!todayOnly" @click="router.push('/today')"
          >只看今日</el-button
        ><el-button v-else @click="router.push('/tasks')">全部任务</el-button
        ><el-button type="primary" @click="open()">创建任务</el-button>
      </div>
    </div>
    <el-card>
      <div v-if="!todayOnly" class="filters">
        <el-select v-model="filters.status" clearable placeholder="任务状态"
          ><el-option
            v-for="item in taskStatusOptions"
            :key="item"
            :value="item"
            :label="zhLabel(item)" /></el-select
        ><el-select v-model="filters.priority" clearable placeholder="优先级"
          ><el-option
            v-for="item in taskPriorityOptions"
            :key="item"
            :value="item"
            :label="zhLabel(item)" /></el-select
        ><el-select v-model="filters.subjectId" clearable placeholder="学科"
          ><el-option
            v-for="subject in subjects"
            :key="subject.id"
            :value="subject.id"
            :label="subject.name"
        /></el-select>
      </div>
      <el-table :data="list"
        ><el-table-column
          prop="plannedDate"
          label="计划日期"
          width="120"
        /><el-table-column
          prop="title"
          label="任务名称"
          min-width="220"
        /><el-table-column label="类型" width="110"
          ><template #default="{ row }">{{
            zhLabel(row.taskType)
          }}</template></el-table-column
        ><el-table-column label="优先级" width="100"
          ><template #default="{ row }"
            ><el-tag
              :type="
                row.priority === 'URGENT'
                  ? 'danger'
                  : row.priority === 'HIGH'
                    ? 'warning'
                    : 'info'
              "
              >{{ zhLabel(row.priority) }}</el-tag
            ></template
          ></el-table-column
        ><el-table-column
          prop="estimatedMinutes"
          label="预计分钟"
          width="100"
        /><el-table-column label="状态" width="120"
          ><template #default="{ row }"
            ><el-tag
              :type="
                row.status === 'COMPLETED'
                  ? 'success'
                  : row.status === 'OVERDUE'
                    ? 'danger'
                    : 'info'
              "
              >{{ zhLabel(row.status) }}</el-tag
            ></template
          ></el-table-column
        ><el-table-column label="操作" width="300" fixed="right"
          ><template #default="{ row }"
            ><el-button
              v-if="['TODO', 'IN_PROGRESS', 'OVERDUE'].includes(row.status)"
              link
              type="primary"
              @click="action(row, 'start')"
              >专注学习</el-button
            ><el-button
              v-if="['TODO', 'IN_PROGRESS', 'OVERDUE'].includes(row.status)"
              link
              type="success"
              @click="action(row, 'complete')"
              >直接完成</el-button
            ><el-button
              v-if="!['COMPLETED', 'CANCELLED'].includes(row.status)"
              link
              @click="open(row)"
              >编辑</el-button
            ><el-button
              v-if="['COMPLETED', 'CANCELLED', 'OVERDUE'].includes(row.status)"
              link
              @click="action(row, 'reopen')"
              >重新打开</el-button
            ><el-button
              v-if="row.status !== 'COMPLETED'"
              link
              type="danger"
              @click="remove(row.id)"
              >删除</el-button
            ></template
          ></el-table-column
        ></el-table
      >
      <el-empty
        v-if="!list.length"
        description="暂无符合条件的学习任务"
      /><el-pagination
        v-if="!todayOnly && total > 10"
        v-model:current-page="page"
        layout="prev, pager, next, total"
        :total="total"
        @current-change="load"
      />
    </el-card>
    <el-dialog
      v-model="dialog"
      :title="editing ? '编辑任务' : '创建任务'"
      width="620px"
      ><el-form label-position="top"
        ><el-form-item label="任务名称"
          ><el-input v-model="form.title"
        /></el-form-item>
        <div class="form-row">
          <el-form-item label="任务类型"
            ><el-select v-model="form.taskType"
              ><el-option
                v-for="item in taskTypeOptions"
                :key="item"
                :value="item"
                :label="zhLabel(item)" /></el-select></el-form-item
          ><el-form-item label="优先级"
            ><el-select v-model="form.priority"
              ><el-option
                v-for="item in taskPriorityOptions"
                :key="item"
                :value="item"
                :label="zhLabel(item)" /></el-select
          ></el-form-item>
        </div>
        <el-form-item label="关联学科"
          ><el-select v-model="form.subjectId" clearable class="full"
            ><el-option
              v-for="subject in subjects"
              :key="subject.id"
              :label="subject.name"
              :value="subject.id" /></el-select
        ></el-form-item>
        <div class="form-row">
          <el-form-item label="计划日期"
            ><el-date-picker
              v-model="form.plannedDate"
              value-format="YYYY-MM-DD" /></el-form-item
          ><el-form-item label="截止时间"
            ><el-date-picker
              v-model="form.deadline"
              type="datetime"
              value-format="YYYY-MM-DDTHH:mm"
          /></el-form-item>
        </div>
        <el-form-item label="预计分钟"
          ><el-input-number
            v-model="form.estimatedMinutes"
            :min="1"
            :max="720" /></el-form-item
        ><el-form-item label="说明"
          ><el-input
            v-model="form.description"
            type="textarea" /></el-form-item></el-form
      ><template #footer
        ><el-button @click="dialog = false">取消</el-button
        ><el-button type="primary" @click="save">保存</el-button></template
      ></el-dialog
    >
    <el-dialog v-model="completeDialog" title="完成任务反馈" width="540px"
      ><el-alert
        title="反馈将生成学习记录，并触发目标进度、通知和推荐策略"
        type="success"
        :closable="false"
      /><el-form label-position="top" class="feedback-form"
        ><div class="form-row">
          <el-form-item label="实际用时（分钟）"
            ><el-input-number
              v-model="feedback.actualMinutes"
              :min="1"
              :max="720" /></el-form-item
          ><el-form-item label="正确率"
            ><el-input-number
              v-model="feedback.accuracyRate"
              :min="0"
              :max="100"
          /></el-form-item>
        </div>
        <el-form-item label="完成质量"
          ><el-rate v-model="feedback.completionQuality" /></el-form-item
        ><el-form-item label="难度"
          ><el-rate v-model="feedback.difficultyScore" /></el-form-item
        ><el-form-item label="学习备注"
          ><el-input
            v-model="feedback.note"
            type="textarea" /></el-form-item></el-form
      ><template #footer
        ><el-button @click="completeDialog = false">取消</el-button
        ><el-button type="success" @click="complete"
          >确认完成</el-button
        ></template
      ></el-dialog
    >
  </div>
</template>
