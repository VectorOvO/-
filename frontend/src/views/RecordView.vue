<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { api } from "../api/http";
import { ElMessage, ElMessageBox } from "element-plus";
import type { StudyRecord, Subject } from "../types";
const list = ref<StudyRecord[]>([]),
  subjects = ref<Subject[]>([]),
  dialog = ref(false),
  editing = ref<number>(),
  form = reactive({
    taskId: undefined as number | undefined,
    subjectId: undefined as number | undefined,
    studyDate: new Date().toISOString().slice(0, 10),
    startTime: "",
    endTime: "",
    durationMinutes: 45,
    accuracyRate: 80,
    concentrationScore: 4,
    difficultyScore: 3,
    note: "",
  });
async function load() {
  list.value = await api({ url: "/study-records/recent/30" });
}
function open(r?: StudyRecord) {
  editing.value = r?.id;
  Object.assign(
    form,
    r || {
      taskId: undefined,
      subjectId: undefined,
      studyDate: new Date().toISOString().slice(0, 10),
      startTime: "",
      endTime: "",
      durationMinutes: 45,
      accuracyRate: 80,
      concentrationScore: 4,
      difficultyScore: 3,
      note: "",
    },
  );
  dialog.value = true;
}
async function save() {
  await api({
    url: editing.value ? `/study-records/${editing.value}` : "/study-records",
    method: editing.value ? "PUT" : "POST",
    data: {
      ...form,
      startTime: form.startTime || null,
      endTime: form.endTime || null,
    },
  });
  ElMessage.success("学习记录已保存");
  dialog.value = false;
  load();
}
async function remove(id: number) {
  await ElMessageBox.confirm("确定删除该记录？", "确认");
  await api({ url: `/study-records/${id}`, method: "DELETE" });
  load();
}
onMounted(async () => {
  subjects.value = await api({ url: "/subjects" });
  load();
});
</script>
<template>
  <div>
    <div class="page-title">
      <div>
        <h1>学习记录</h1>
        <p>最近三十天真实学习明细</p>
      </div>
      <el-button type="primary" @click="open()">新增记录</el-button>
    </div>
    <el-card
      ><el-table :data="list"
        ><el-table-column
          prop="studyDate"
          label="日期"
          width="120"
        /><el-table-column label="学科" width="150"
          ><template #default="{ row }">{{
            subjects.find((s) => s.id === row.subjectId)?.name || "—"
          }}</template></el-table-column
        ><el-table-column
          prop="durationMinutes"
          label="学习分钟"
          width="110"
        /><el-table-column prop="accuracyRate" label="正确率" width="100"
          ><template #default="{ row }"
            >{{ row.accuracyRate ?? "—"
            }}<span v-if="row.accuracyRate">%</span></template
          ></el-table-column
        ><el-table-column prop="note" label="学习备注" /><el-table-column
          label="操作"
          width="130"
          ><template #default="{ row }"
            ><el-button link @click="open(row)">编辑</el-button
            ><el-button link type="danger" @click="remove(row.id)"
              >删除</el-button
            ></template
          ></el-table-column
        ></el-table
      ><el-empty v-if="!list.length" description="暂无学习记录" /></el-card
    ><el-dialog
      v-model="dialog"
      :title="editing ? '编辑记录' : '新增学习记录'"
      width="560"
      ><el-form label-position="top"
        ><el-form-item label="学科"
          ><el-select v-model="form.subjectId" class="full"
            ><el-option
              v-for="s in subjects"
              :key="s.id"
              :label="s.name"
              :value="s.id" /></el-select
        ></el-form-item>
        <div class="form-row">
          <el-form-item label="学习日期"
            ><el-date-picker
              v-model="form.studyDate"
              value-format="YYYY-MM-DD" /></el-form-item
          ><el-form-item label="学习时长"
            ><el-input-number
              v-model="form.durationMinutes"
              :min="1"
              :max="720"
          /></el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="开始时间"
            ><el-time-picker
              v-model="form.startTime"
              value-format="HH:mm:ss" /></el-form-item
          ><el-form-item label="结束时间"
            ><el-time-picker v-model="form.endTime" value-format="HH:mm:ss"
          /></el-form-item>
        </div>
        <el-form-item label="正确率"
          ><el-slider v-model="form.accuracyRate" /></el-form-item
        ><el-form-item label="专注度"
          ><el-rate v-model="form.concentrationScore" /></el-form-item
        ><el-form-item label="难度"
          ><el-rate v-model="form.difficultyScore" /></el-form-item
        ><el-form-item label="备注"
          ><el-input
            v-model="form.note"
            type="textarea" /></el-form-item></el-form
      ><template #footer
        ><el-button @click="dialog = false">取消</el-button
        ><el-button type="primary" @click="save">保存</el-button></template
      ></el-dialog
    >
  </div>
</template>
