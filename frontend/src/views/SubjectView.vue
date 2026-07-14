<script setup lang="ts">
import { onMounted, reactive, ref } from "vue";
import { api } from "../api/http";
import { ElMessage, ElMessageBox } from "element-plus";
import type { Subject } from "../types";
const list = ref<Subject[]>([]),
  dialog = ref(false),
  editing = ref<number>(),
  form = reactive({
    name: "",
    category: "",
    targetLevel: 5,
    currentLevel: 3,
    weaknessLevel: 3,
    colorTag: "#497eff",
    sortOrder: 0,
  });
async function load() {
  list.value = await api({ url: "/subjects" });
}
function open(s?: Subject) {
  editing.value = s?.id;
  Object.assign(
    form,
    s || {
      name: "",
      category: "",
      targetLevel: 5,
      currentLevel: 3,
      weaknessLevel: 3,
      colorTag: "#497eff",
      sortOrder: 0,
    },
  );
  dialog.value = true;
}
async function save() {
  await api({
    url: editing.value ? `/subjects/${editing.value}` : "/subjects",
    method: editing.value ? "PUT" : "POST",
    data: form,
  });
  ElMessage.success("保存成功");
  dialog.value = false;
  load();
}
async function remove(id: number) {
  await ElMessageBox.confirm(
    "仅未被任务引用的学科可以删除，是否继续？",
    "删除确认",
    { type: "warning" },
  );
  await api({ url: `/subjects/${id}`, method: "DELETE" });
  load();
}
onMounted(load);
</script>
<template>
  <div>
    <div class="page-title">
      <div>
        <h1>学科管理</h1>
        <p>水平与薄弱度将参与计划时间分配</p>
      </div>
      <el-button type="primary" @click="open()">新增学科</el-button>
    </div>
    <div class="subject-grid">
      <el-card v-for="s in list" :key="s.id" class="subject-card"
        ><div class="subject-color" :style="{ background: s.colorTag }"></div>
        <div class="subject-main">
          <div class="card-head">
            <h3>{{ s.name }}</h3>
            <el-tag>{{ s.category || "未分类" }}</el-tag>
          </div>
          <div class="level-row">
            <span>当前水平</span
            ><el-rate :model-value="s.currentLevel" disabled />
          </div>
          <div class="level-row">
            <span>目标水平</span
            ><el-rate :model-value="s.targetLevel" disabled />
          </div>
          <div class="level-row">
            <span>薄弱程度</span
            ><el-progress
              :percentage="s.weaknessLevel * 20"
              :color="s.colorTag"
            />
          </div>
          <div class="actions">
            <el-button link type="primary" @click="open(s)">编辑</el-button
            ><el-button link type="danger" @click="remove(s.id)"
              >删除</el-button
            >
          </div>
        </div></el-card
      ><el-empty v-if="!list.length" description="先创建一个学习学科" />
    </div>
    <el-dialog
      v-model="dialog"
      :title="editing ? '编辑学科' : '新增学科'"
      width="520"
      ><el-form label-width="90"
        ><el-form-item label="学科名称"
          ><el-input v-model="form.name" /></el-form-item
        ><el-form-item label="分类"
          ><el-input v-model="form.category" /></el-form-item
        ><el-form-item label="当前水平"
          ><el-slider
            v-model="form.currentLevel"
            :min="1"
            :max="5"
            show-stops /></el-form-item
        ><el-form-item label="目标水平"
          ><el-slider
            v-model="form.targetLevel"
            :min="1"
            :max="5"
            show-stops /></el-form-item
        ><el-form-item label="薄弱程度"
          ><el-slider
            v-model="form.weaknessLevel"
            :min="1"
            :max="5"
            show-stops /></el-form-item
        ><el-form-item label="颜色"
          ><el-color-picker v-model="form.colorTag" /></el-form-item></el-form
      ><template #footer
        ><el-button @click="dialog = false">取消</el-button
        ><el-button type="primary" @click="save">保存</el-button></template
      ></el-dialog
    >
  </div>
</template>
