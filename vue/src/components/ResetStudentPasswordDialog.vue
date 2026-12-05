<template>
  <el-dialog
    append-to-body
    v-model="visible"
    title="重置学生密码"
    width="min(460px, 94vw)"
    @closed="clear"
  >
    <p>{{ student.name }}（{{ student.username }}）</p>
    <p>原密码已加密保存，无法查看。重置后学生须使用新密码登录。</p>
    <el-form label-width="90px">
      <el-form-item label="新密码"
        ><el-input
          v-model="password"
          type="password"
          show-password
          autocomplete="new-password"
          placeholder="6～32 位"
      /></el-form-item>
      <el-form-item label="确认密码"
        ><el-input
          v-model="confirmPassword"
          type="password"
          show-password
          autocomplete="new-password"
      /></el-form-item>
    </el-form>
    <template #footer
      ><el-button @click="visible = false">取消</el-button
      ><el-button
        type="primary"
        :loading="submitting"
        @click="submit"
        >确认重置</el-button
      ></template
    >
  </el-dialog>
</template>
<script>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
export default {
  name: 'ResetStudentPasswordDialog',
  data: () => ({
    visible: false,
    submitting: false,
    student: {},
    password: '',
    confirmPassword: '',
  }),
  methods: {
    open(student) {
      this.clear();
      this.student = student;
      this.visible = true;
    },
    clear() {
      this.password = '';
      this.confirmPassword = '';
      this.student = {};
    },
    async submit() {
      if (this.submitting) return;
      if (this.password.length < 6 || this.password.length > 32)
        return ElMessage.warning('密码须为 6～32 位');
      if (this.password !== this.confirmPassword) return ElMessage.warning('两次密码输入不一致');
      this.submitting = true;
      try {
        const res = await request.put(
          '/stu/resetPassword/' + encodeURIComponent(this.student.username),
          { newPassword: this.password }
        );
        if (res.code !== '0') return ElMessage.error(res.msg);
        this.visible = false;
        ElMessage.success('密码已重置');
      } catch (e) {
        ElMessage.error('重置失败，请稍后重试');
      } finally {
        this.submitting = false;
      }
    },
  },
};
</script>
