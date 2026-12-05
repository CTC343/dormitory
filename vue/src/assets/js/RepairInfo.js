import {
  createPageLoader,
  createPageResetHandler,
  createDeleteHandler,
  createValidatedSaveHandler,
} from '@/utils/sharedPageMethods';
import request from '@/utils/request';
import RepairPhotos from '@/components/RepairPhotos.vue';
const { ElMessage, ElMessageBox } = require('element-plus');
export default {
  name: 'RepairInfo',
  components: {
    RepairPhotos,
  },
  data() {
    const checkOrderState = (rule, value, callback) => {
      if (this.judge) {
        if (value === '未完成' && this.form.orderFinishTime === null) {
          callback();
        } else if (value === '完成' && this.form.orderFinishTime !== null) {
          callback();
        } else {
          callback(new Error('请检查订单完成状态与选择时间是否匹配'));
        }
      } else {
        callback();
      }
    };
    return {
      buildTimeDisabled: true,
      loading: true,
      disabled: false,
      judge: false,
      dialogVisible: false,
      detailDialog: false,
      search: '',
      currentPage: 1,
      pageSize: 10,
      total: 0,
      tableData: [],
      detail: {},
      form: {},
      rules: {
        title: [
          {
            required: true,
            message: '请输入标题',
            trigger: 'blur',
          },
        ],
        content: [
          {
            required: true,
            message: '请输入内容',
            trigger: 'blur',
          },
        ],
        repairer: [
          {
            required: true,
            message: '请输入申请人',
            trigger: 'blur',
          },
        ],
        orderBuildTime: [
          {
            required: true,
            message: '请选择时间',
            trigger: 'blur',
          },
        ],
        state: [],
      },
      finishTime: {
        display: 'none',
      },
      aiLoading: false,
      aiSubmitting: false,
      aiPending: [],
      aiTotal: 0,
      aiPageNum: 1,
      aiPageSize: 10,
      aiSearch: '',
      aiDialog: false,
      aiDetail: {},
      aiDecision: {},
      metrics: {},
      categoryOptions: [
        {
          value: 'ELECTRICAL',
          label: '电路故障',
        },
        {
          value: 'PLUMBING',
          label: '给排水故障',
        },
        {
          value: 'NETWORK',
          label: '网络故障',
        },
        {
          value: 'DOOR_LOCK',
          label: '门锁故障',
        },
        {
          value: 'AIR_CONDITIONER',
          label: '空调故障',
        },
        {
          value: 'FURNITURE',
          label: '家具设施',
        },
        {
          value: 'PUBLIC_AREA',
          label: '公共区域',
        },
        {
          value: 'OTHER',
          label: '其他',
        },
      ],
      urgencyOptions: [
        {
          value: 'EMERGENCY',
          label: '紧急',
        },
        {
          value: 'HIGH',
          label: '高',
        },
        {
          value: 'NORMAL',
          label: '普通',
        },
        {
          value: 'LOW',
          label: '低',
        },
      ],
      departmentOptions: [
        {
          value: 'WATER_ELECTRIC',
          label: '水电维修组',
        },
        {
          value: 'NETWORK_OPERATIONS',
          label: '网络运维组',
        },
        {
          value: 'FACILITY_MAINTENANCE',
          label: '设施维修组',
        },
        {
          value: 'CAMPUS_EMERGENCY',
          label: '校园应急协调组',
        },
        {
          value: 'GENERAL_SERVICES',
          label: '综合维修组',
        },
      ],
    };
  },
  created() {
    this.load();
    this.loadAiPending();
    this.loadMetrics();
    this.loading = true;
    setTimeout(() => {
      this.loading = false;
    }, 1000);
  },
  methods: {
    load: createPageLoader('/repair'),
    reset: createPageResetHandler('/repair'),
    filterTag(value, row) {
      return row.state === value;
    },
    showDetail(row) {
      this.detailDialog = true;
      this.$nextTick(() => {
        this.detail = row;
      });
    },
    closeDetails() {
      this.detailDialog = false;
    },
    add() {
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.form.resetFields();
        this.buildTimeDisabled = false;
        this.finishTime = {
          display: 'none',
        };
        this.disabled = false;
        this.form = {};
        this.judge = false;
      });
    },
    save: createValidatedSaveHandler('/repair'),
    cancel() {
      this.$refs.form.resetFields();
      this.dialogVisible = false;
    },
    handleEdit(row) {
      this.judge = true;
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.form.resetFields();
        this.form = JSON.parse(JSON.stringify(row));
        this.disabled = true;
        this.buildTimeDisabled = true;
        this.finishTime = {
          display: 'flex',
        };
      });
    },
    handleDelete: createDeleteHandler('/repair'),
    handleSizeChange(pageSize) {
      this.pageSize = pageSize;
      this.load();
    },
    handleCurrentChange(pageNum) {
      this.currentPage = pageNum;
      this.load();
    },
    loadAiPending() {
      this.aiLoading = true;
      request
        .get('/repair/ai/pending', {
          params: {
            pageNum: this.aiPageNum,
            pageSize: this.aiPageSize,
            search: this.aiSearch,
          },
        })
        .then((res) => {
          if (res.code === '0') {
            this.aiPending = res.data.records || [];
            this.aiTotal = res.data.total || 0;
          } else {
            ElMessage({
              message: res.msg,
              type: 'error',
            });
          }
        })
        .finally(() => {
          this.aiLoading = false;
        });
    },
    refreshAiPanel() {
      this.loadAiPending();
      this.loadMetrics(true);
    },
    openAiReview(row) {
      this.aiDetail = row;
      this.aiDecision = {
        category: row.category || 'OTHER',
        urgency: row.urgency || 'NORMAL',
        department: row.department || 'GENERAL_SERVICES',
        operatorComment: '',
      };
      this.aiDialog = true;
    },
    confirmAi() {
      if (!this.aiDecision.category || !this.aiDecision.urgency || !this.aiDecision.department) {
        ElMessage({
          message: '请完整选择类别、紧急程度和处理部门',
          type: 'warning',
        });
        return;
      }
      this.aiSubmitting = true;
      request
        .post(`/repair/ai/${this.aiDetail.requestId}/confirm`, this.aiDecision)
        .then((res) => {
          if (res.code === '0') {
            ElMessage({
              message: `正式工单已创建，工单号 ${res.data.repairId}`,
              type: 'success',
            });
            this.aiDialog = false;
            this.loadAiPending();
            this.load();
          } else {
            ElMessage({
              message: res.msg,
              type: 'error',
            });
          }
        })
        .finally(() => {
          this.aiSubmitting = false;
        });
    },
    rejectAi() {
      ElMessageBox.prompt('请输入拒绝原因', '拒绝 AI 报修申请', {
        confirmButtonText: '确认拒绝',
        cancelButtonText: '取消',
        inputValidator: (value) => Boolean(value && value.trim()),
        inputErrorMessage: '拒绝原因不能为空',
      })
        .then(({ value }) =>
          request
            .post(`/repair/ai/${this.aiDetail.requestId}/reject`, {
              reason: value,
            })
            .then((res) => {
              if (res.code === '0') {
                ElMessage({
                  message: '申请已拒绝',
                  type: 'success',
                });
                this.aiDialog = false;
                this.loadAiPending();
              } else {
                ElMessage({
                  message: res.msg,
                  type: 'error',
                });
              }
            })
        )
        .catch(() => {});
    },
    parseJson(value) {
      if (Array.isArray(value)) return value;
      try {
        const parsed = JSON.parse(value || '[]');
        return Array.isArray(parsed) ? parsed : [];
      } catch (e) {
        return [];
      }
    },
    confidencePercent(value) {
      return `${Math.round((Number(value) || 0) * 100)}%`;
    },
    loadMetrics(showError = false) {
      request
        .get('/repair/ai/metrics')
        .then((res) => {
          if (res.code === '0') {
            this.metrics = res.data || {};
          } else if (showError) {
            ElMessage({
              message: res.msg || 'AI 指标暂时不可用',
              type: 'warning',
            });
          }
        })
        .catch(() => {
          if (showError) {
            ElMessage({
              message: 'AI 指标暂时不可用',
              type: 'warning',
            });
          }
        });
    },
    metricPercent(value) {
      return Math.round((Number(value) || 0) * 1000) / 10;
    },
  },
};
