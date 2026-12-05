import {
  initializePagedView,
  createPageLoader,
  createPageResetHandler,
  addAccountRecord,
  togglePasswordEditing,
  editAccountRecord,
  createAsyncDeleteHandler,
} from '@/utils/sharedPageMethods';
import request from '@/utils/request';
import ResetStudentPasswordDialog from '@/components/ResetStudentPasswordDialog.vue';
const { ElMessage } = require('element-plus');
export default {
  name: 'StuInfo',
  components: {
    ResetStudentPasswordDialog,
  },
  computed: {
    isAdmin() {
      return JSON.parse(sessionStorage.getItem('identity') || 'null') === 'admin';
    },
  },
  data() {
    const checkPhone = (rule, value, callback) => {
      const phoneReg = /^1[3|4|5|6|7|8][0-9]{9}$/;
      if (!value) {
        return callback(new Error('电话号码不能为空'));
      }
      setTimeout(() => {
        if (!Number.isInteger(+value)) {
          callback(new Error('请输入数字值'));
        } else {
          if (phoneReg.test(value)) {
            callback();
          } else {
            callback(new Error('电话号码格式不正确'));
          }
        }
      }, 100);
    };
    const checkPass = (rule, value, callback) => {
      if (this.judge === false || !this.editJudge) {
        if (!value) {
          callback(new Error('请再次输入密码'));
        } else if (value !== this.form.password) {
          callback(new Error('两次输入密码不一致!'));
        } else {
          callback();
        }
      } else {
        callback();
      }
    };
    const checkPassword = (rule, value, callback) => {
      if (this.judge !== false && this.editJudge) return callback();
      if (!value) return callback(new Error('请输入密码'));
      if (value.length < 6 || value.length > 32) {
        return callback(new Error('长度应为 6 到 32 个字符'));
      }
      callback();
    };
    return {
      showpassword: true,
      judgeAddOrEdit: true,
      loading: true,
      editJudge: true,
      disabled: false,
      judge: false,
      dialogVisible: false,
      search: '',
      currentPage: 1,
      pageSize: 10,
      total: 0,
      tableData: [],
      form: {
        username: '',
        name: '',
        age: '',
        gender: '',
        phoneNum: '',
        email: '',
      },
      rules: {
        username: [
          {
            required: true,
            message: '请输入学号',
            trigger: 'blur',
          },
          {
            pattern: /^[a-zA-Z0-9]{4,20}$/,
            message: '必须由 4 到 20 个字母或数字组成',
            trigger: 'blur',
          },
        ],
        name: [
          {
            required: true,
            message: '请输入姓名',
            trigger: 'blur',
          },
          {
            min: 1,
            max: 30,
            message: '姓名须为 1～30 个字符',
            trigger: 'blur',
          },
        ],
        age: [
          {
            required: true,
            message: '请输入年龄',
            trigger: 'blur',
          },
          {
            type: 'number',
            message: '年龄必须为数字值',
            trigger: 'blur',
          },
          {
            pattern: /^(1|[1-9]\d?|100)$/,
            message: '范围：1-100',
            trigger: 'blur',
          },
        ],
        gender: [
          {
            required: true,
            message: '请选择性别',
            trigger: 'change',
          },
        ],
        phoneNum: [
          {
            required: true,
            validator: checkPhone,
            trigger: 'blur',
          },
        ],
        email: [
          {
            type: 'email',
            message: '请输入正确的邮箱地址',
            trigger: 'blur',
          },
        ],
        password: [
          {
            validator: checkPassword,
            trigger: 'blur',
          },
        ],
        checkPass: [
          {
            validator: checkPass,
            trigger: 'blur',
          },
        ],
      },
      editDisplay: {
        display: 'block',
      },
      display: {
        display: 'none',
      },
    };
  },
  created: initializePagedView,
  methods: {
    load: createPageLoader('/stu'),
    reset: createPageResetHandler('/stu'),
    filterTag(value, row) {
      return row.gender === value;
    },
    add: addAccountRecord,
    save() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          if (this.judge === false) {
            request.post('/stu/add', this.form).then((res) => {
              console.log(res);
              if (res.code === '0') {
                ElMessage({
                  message: '新增成功',
                  type: 'success',
                });
                this.search = '';
                this.loading = true;
                this.load();
                this.dialogVisible = false;
              } else {
                ElMessage({
                  message: res.msg,
                  type: 'error',
                });
              }
            });
          } else {
            request.put('/stu/update', this.form).then((res) => {
              console.log(res);
              if (res.code === '0') {
                ElMessage({
                  message: '修改成功',
                  type: 'success',
                });
                this.search = '';
                this.load();
                this.dialogVisible = false;
              } else {
                ElMessage({
                  message: res.msg,
                  type: 'error',
                });
              }
            });
          }
        }
      });
    },
    cancel() {
      this.$refs.form.resetFields();
      this.display = {
        display: 'none',
      };
      this.editJudge = true;
      this.disabled = true;
      this.showpassword = true;
      this.dialogVisible = false;
    },
    EditPass: togglePasswordEditing,
    handleEdit: editAccountRecord,
    handleDelete: createAsyncDeleteHandler('/stu'),
    handleSizeChange(pageSize) {
      this.pageSize = pageSize;
      this.load();
    },
    handleCurrentChange(pageNum) {
      this.currentPage = pageNum;
      this.load();
    },
  },
};
