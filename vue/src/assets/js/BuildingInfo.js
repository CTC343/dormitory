import {
  initializePagedView,
  createPageLoader,
  createPageResetHandler,
  editBasicRecord,
  createDeleteHandler,
} from '@/utils/sharedPageMethods';
import request from '@/utils/request';
const { ElMessage } = require('element-plus');
export default {
  name: 'BuildingInfo',
  components: {},
  data() {
    return {
      loading: true,
      disabled: false,
      judge: false,
      dialogVisible: false,
      search: '',
      currentPage: 1,
      pageSize: 10,
      total: 0,
      tableData: [],
      form: {
        dormBuildId: '',
        dormBuildName: '',
        dormBuildDetail: '',
      },
      rules: {
        dormBuildId: [
          {
            required: true,
            message: '请输入编号',
            trigger: 'blur',
          },
          {
            pattern: /^(1|[1-9]\d?|100)$/,
            message: '范围：1-100',
            trigger: 'blur',
          },
        ],
        dormBuildName: [
          {
            required: true,
            message: '请输入名称',
            trigger: 'blur',
          },
        ],
        dormBuildDetail: [
          {
            required: true,
            message: '请选择楼宇类型',
            trigger: 'change',
          },
        ],
      },
    };
  },
  created: initializePagedView,
  methods: {
    load: createPageLoader('/building'),
    reset: createPageResetHandler('/building'),
    filterTag(value, row) {
      return row.dormBuildDetail === value;
    },
    add() {
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.form.resetFields();
        this.disabled = false;
        this.form = {};
        this.judge = false;
      });
    },
    save() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          if (this.judge === false) {
            request.post('/building/add', this.form).then((res) => {
              console.log(res);
              if (res.code === '0') {
                ElMessage({
                  message: '新增成功',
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
          } else {
            request.put('/building/update', this.form).then((res) => {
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
      this.dialogVisible = false;
    },
    handleEdit: editBasicRecord,
    handleDelete: createDeleteHandler('/building'),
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
