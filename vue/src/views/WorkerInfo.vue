<template>
  <div class="worker-page">
    <el-card>
      <div class="heading"
        ><div
          ><h2>维修工管理</h2
          ><p>维护维修工账号、姓名和电话。学生仅能看到在用维修工的姓名与电话。</p></div
        ><el-button
          type="primary"
          @click="open()"
          >新增维修工</el-button
        ></div
      >
      <p class="mobile-table-hint">左右滑动表格，查看完整信息与操作</p>
      <el-table
        :data="rows"
        v-loading="loading"
        empty-text="暂无维修工，请先新增账号"
      >
        <el-table-column
          prop="username"
          label="登录账号"
        />
        <el-table-column
          prop="name"
          label="姓名"
        />
        <el-table-column
          prop="phoneNum"
          label="电话"
        />
        <el-table-column label="状态"
          ><template #default="{ row }"
            ><el-tag :type="row.active === 1 ? 'success' : 'info'">{{
              row.active === 1 ? '在用' : '停用'
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column label="操作"
          ><template #default="{ row }"
            ><el-button
              size="small"
              @click="open(row)"
              >编辑</el-button
            ></template
          ></el-table-column
        >
      </el-table>
    </el-card>
    <el-dialog
      append-to-body
      v-model="visible"
      :title="editing ? '编辑维修工' : '新增维修工'"
      width="min(480px, 94vw)"
      @closed="form = {}"
    >
      <el-form label-width="90px">
        <el-form-item
          label="登录账号"
          required
          ><el-input
            v-model="form.username"
            :disabled="editing"
            placeholder="4～20位字母或数字"
        /></el-form-item>
        <el-form-item
          label="姓名"
          required
          ><el-input
            v-model="form.name"
            maxlength="50"
        /></el-form-item>
        <el-form-item
          label="电话"
          required
          ><el-input
            v-model="form.phoneNum"
            maxlength="11"
        /></el-form-item>
        <el-form-item
          :label="editing ? '重置密码' : '初始密码'"
          :required="!editing"
          ><el-input
            v-model="form.password"
            show-password
            autocomplete="new-password"
            :placeholder="editing ? '留空保留原密码' : '6～32位'"
        /></el-form-item>
        <el-form-item label="状态"
          ><el-radio-group v-model="form.active"
            ><el-radio :label="1">在用</el-radio
            ><el-radio :label="0">停用</el-radio></el-radio-group
          ></el-form-item
        >
      </el-form>
      <template #footer
        ><el-button @click="visible = false">取消</el-button
        ><el-button
          type="primary"
          :loading="saving"
          @click="save"
          >保存</el-button
        ></template
      >
    </el-dialog>
  </div>
</template>
<script>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
export default {
  name: 'WorkerInfo',
  data: () => ({
    rows: [],
    loading: false,
    visible: false,
    editing: false,
    saving: false,
    form: {},
  }),
  created() {
    this.load();
  },
  methods: {
    async load() {
      this.loading = true;
      try {
        const r = await request.get('/worker/all');
        if (r.code === '0') this.rows = r.data;
        else ElMessage.error(r.msg);
      } catch (e) {
        ElMessage.error('维修工信息加载失败');
      } finally {
        this.loading = false;
      }
    },
    open(row) {
      this.editing = !!row;
      this.form = row
        ? { ...row, password: '' }
        : { username: '', name: '', phoneNum: '', password: '', active: 1 };
      this.visible = true;
    },
    async save() {
      if (this.saving) return;
      this.saving = true;
      try {
        const r = await request[this.editing ? 'put' : 'post'](
          '/worker/' + (this.editing ? 'update' : 'add'),
          this.form
        );
        if (r.code !== '0') return ElMessage.error(r.msg);
        this.visible = false;
        ElMessage.success('保存成功');
        await this.load();
      } catch (e) {
        ElMessage.error('保存失败，请稍后重试');
      } finally {
        this.saving = false;
      }
    },
  },
};
</script>
<style scoped>
.worker-page {
  padding: 20px;
}
.heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}
h2 {
  margin: 0 0 10px;
}
p {
  color: var(--text-secondary);
  font-size: 13px;
}
</style>
