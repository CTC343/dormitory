import {
  initializePagedView,
  createPageLoader,
  createPageResetHandler,
  editBasicRecord,
  createValidatedSaveHandler,
} from '@/utils/sharedPageMethods';
import request from '@/utils/request';
const { ElMessage } = require('element-plus');
export default {
  name: 'VisitorInfo',
  components: {},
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
      detail: {},
      form: {},
      rules: {
        visitorName: [
          {
            required: true,
            message: '请输入姓名',
            trigger: 'blur',
          },
          {
            pattern: /^(?:[\u4E00-\u9FA5·]{2,10})$/,
            message: '必须由 2 到 10 个汉字组成',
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
        dormBuildId: [
          {
            required: true,
            message: '请输入被访楼栋',
            trigger: 'change',
          },
        ],
        dormRoomId: [
          {
            required: true,
            message: '请输入被访房间',
            trigger: 'change',
          },
        ],
        visitTime: [
          {
            required: true,
            message: '请选择时间',
            trigger: 'change',
          },
        ],
        content: [
          {
            required: true,
            message: '请输入来访信息',
            trigger: 'change',
          },
        ],
      },
    };
  },
  computed: {
    isDormManager() {
      return JSON.parse(sessionStorage.getItem('identity') || '""') === 'dormManager';
    },
  },
  created: initializePagedView,
  methods: {
    load: createPageLoader('/visitor'),
    reset: createPageResetHandler('/visitor'),
    filterTag(value, row) {
      return row.gender === value;
    },
    showDetail(row) {
      this.detailDialog = true;
      this.$nextTick(() => {
        this.detail = row;
      });
    },
    closeDetailDialog() {
      this.detailDialog = false;
    },
    add() {
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.form.resetFields();
        this.disabled = false;
        const user = JSON.parse(sessionStorage.getItem('user') || 'null');
        this.form = {
          dormBuildId: this.isDormManager && user ? Number(user.dormBuildId) : null,
          dormRoomId: null,
        };
        this.judge = false;
      });
    },
    save: createValidatedSaveHandler('/visitor'),
    cancel() {
      this.$refs.form.resetFields();
      this.dialogVisible = false;
    },
    handleEdit: editBasicRecord,
    async handleDelete(id) {
      console.log(id);
      request.delete('/visitor/delete/' + id).then((res) => {
        if (res.code === '0') {
          ElMessage({
            message: '删除成功',
            type: 'success',
          });
          this.search = '';
          this.load();
        } else {
          ElMessage({
            message: res.msg,
            type: 'error',
          });
        }
      });
    },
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
