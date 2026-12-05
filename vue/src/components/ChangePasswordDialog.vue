<template>
  <el-dialog
    append-to-body
    v-model="visible"
    title="修改密码"
    width="min(460px, 94vw)"
    @closed="clear"
  >
    <el-form
      label-width="100px"
      @submit.prevent="submit"
    >
      <el-form-item label="原密码"
        ><el-input
          v-model="form.oldPassword"
          type="password"
          show-password
          autocomplete="current-password"
      /></el-form-item>
      <el-form-item label="新密码"
        ><el-input
          v-model="form.newPassword"
          type="password"
          show-password
          autocomplete="new-password"
          placeholder="6～32 位"
      /></el-form-item>
      <el-form-item label="确认新密码"
        ><el-input
          v-model="form.confirmPassword"
          type="password"
          show-password
          autocomplete="new-password"
          @keyup.enter="submit"
      /></el-form-item>
    </el-form>
    <p>修改成功后，请使用新密码重新登录。</p>
    <template #footer
      ><el-button @click="visible = false">取消</el-button
      ><el-button
        type="primary"
        :loading="submitting"
        @click="submit"
        >确认修改</el-button
      ></template
    >
  </el-dialog>
</template>
<script>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
export default {
  name: 'ChangePasswordDialog',
  data: () => ({
    visible: false,
    submitting: false,
    form: { oldPassword: '', newPassword: '', confirmPassword: '' },
  }),
  methods: {
    open() {
      this.clear();
      this.visible = true;
    },
    clear() {
      this.form = { oldPassword: '', newPassword: '', confirmPassword: '' };
    },
    async submit() {
      if (this.submitting) return;
      if (!this.form.oldPassword) return ElMessage.warning('请输入原密码');
      if (this.form.newPassword.length < 6 || this.form.newPassword.length > 32)
        return ElMessage.warning('新密码须为 6～32 位');
      if (this.form.newPassword !== this.form.confirmPassword)
        return ElMessage.warning('两次输入的新密码不一致');
      this.submitting = true;
      try {
        const res = await request.put('/main/password', this.form);
        if (res.code !== '0') return ElMessage.error(res.msg);
        this.visible = false;
        sessionStorage.clear();
        ElMessage.success('密码修改成功，请用新密码登录');
        this.$router.replace('/Login');
      } catch (e) {
        ElMessage.error('修改失败，请稍后重试');
      } finally {
        this.submitting = false;
      }
    },
  },
};
</script>
