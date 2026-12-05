<template>
  <el-dialog
    append-to-body
    v-model="visible"
    title="学生注册"
    width="min(500px, 94vw)"
    @closed="clear"
  >
    <el-form label-width="90px">
      <el-form-item
        label="学号"
        required
        ><el-input
          v-model="form.username"
          maxlength="20"
          placeholder="4～20 位字母或数字"
      /></el-form-item>
      <el-form-item
        label="姓名"
        required
        ><el-input
          v-model="form.name"
          maxlength="30"
      /></el-form-item>
      <el-form-item
        label="性别"
        required
        ><el-radio-group v-model="form.gender"
          ><el-radio label="男">男</el-radio><el-radio label="女">女</el-radio></el-radio-group
        ></el-form-item
      >
      <el-form-item
        label="年龄"
        required
        ><el-input-number
          v-model="form.age"
          :min="1"
          :max="100"
      /></el-form-item>
      <el-form-item
        label="手机号"
        required
        ><el-input
          v-model="form.phoneNum"
          maxlength="11"
      /></el-form-item>
      <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
      <el-form-item
        label="密码"
        required
        ><el-input
          v-model="form.password"
          type="password"
          show-password
          autocomplete="new-password"
          placeholder="6～32 位"
      /></el-form-item>
      <el-form-item
        label="确认密码"
        required
        ><el-input
          v-model="confirmPassword"
          type="password"
          show-password
          autocomplete="new-password"
      /></el-form-item>
    </el-form>
    <p>注册后仅可自行修改手机号，其他资料请联系宿管或超管。</p>
    <template #footer
      ><el-button @click="visible = false">取消</el-button
      ><el-button
        type="primary"
        :loading="submitting"
        @click="submit"
        >注册</el-button
      ></template
    >
  </el-dialog>
</template>
<script>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
const blank = () => ({
  username: '',
  name: '',
  gender: '',
  age: 18,
  phoneNum: '',
  email: '',
  password: '',
});
export default {
  name: 'StudentRegisterDialog',
  emits: ['registered'],
  data: () => ({ visible: false, submitting: false, form: blank(), confirmPassword: '' }),
  methods: {
    open() {
      this.clear();
      this.visible = true;
    },
    clear() {
      this.form = blank();
      this.confirmPassword = '';
    },
    async submit() {
      if (this.submitting) return;
      if (this.form.password.length < 6 || this.form.password.length > 32)
        return ElMessage.warning('密码须为 6～32 位');
      if (this.form.password !== this.confirmPassword)
        return ElMessage.warning('两次密码输入不一致');
      this.submitting = true;
      try {
        const res = await request.post('/stu/register', this.form);
        if (res.code !== '0') return ElMessage.error(res.msg);
        this.$emit('registered', this.form.username);
        this.visible = false;
        ElMessage.success('注册成功，请登录');
      } catch (e) {
        ElMessage.error('注册失败，请稍后重试');
      } finally {
        this.submitting = false;
      }
    },
  },
};
</script>
