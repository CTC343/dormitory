import request from "@/utils/request";
import RepairPhotoUploader from '@/components/RepairPhotoUploader.vue';
import RepairPhotos from '@/components/RepairPhotos.vue';
import {createStudentApplicationDraft} from '@/utils/studentApplicationDraft';

const {ElMessage} = require("element-plus");

export default {
    name: "ApplyRepairInfo",
    components: {RepairPhotoUploader, RepairPhotos},
    mixins: [createStudentApplicationDraft({name: 'repair', fields: ['title', 'content', 'beforePhoto']})],
    data() {
        return {
            name: "",
            username: "",
            workers: [],
            directoryLoading: false,
            photoBusy: false,
            orders: [],
            ordersTotal: 0,
            ordersPage: 1,
            ordersLoading: false,
            repairDetailDialog: false,
            repairDetail: {},
            aiLoading: false,
            manualLoading: false,
            aiResult: null,
            myRequests: [],
            feedbackDialog: false,
            feedbackForm: {},
            feedbackReasons: [
                {value: "CLASSIFICATION_ERROR", label: "分类错误"},
                {value: "URGENCY_ERROR", label: "紧急程度错误"},
                {value: "RETRIEVAL_ERROR", label: "SOP 检索错误"},
                {value: "UNSUPPORTED_ANSWER", label: "回答缺少依据"},
                {value: "UNCLEAR_EXPLANATION", label: "解释不清楚"},
                {value: "OTHER", label: "其他"},
            ],
            categoryOptions: [
                {value: "ELECTRICAL", label: "电路故障"},
                {value: "PLUMBING", label: "给排水故障"},
                {value: "NETWORK", label: "网络故障"},
                {value: "DOOR_LOCK", label: "门锁故障"},
                {value: "AIR_CONDITIONER", label: "空调故障"},
                {value: "FURNITURE", label: "家具设施"},
                {value: "PUBLIC_AREA", label: "公共区域"},
                {value: "OTHER", label: "其他"},
            ],
            form: {
                dormBuildId: "",
                dormRoomId: "",
                repairer: "",
                title: "",
                content: "",
                beforePhoto: '',
                orderBuildTime: "",
            },
            rules: {
                dormBuildId: [{required: true, message: "未获取到楼宇号", trigger: "blur"}],
                dormRoomId: [{required: true, message: "未获取到房间号", trigger: "blur"}],
                repairer: [{required: true, message: "未获取到申请人", trigger: "blur"}],
                title: [{required: true, message: "请输入标题", trigger: "blur"}],
                content: [{required: true, min: 4, max: 2000, message: "请填写4～2000字的问题描述", trigger: "blur"}],
                beforePhoto: [{required: true, message: '请拍摄并上传现场照片', trigger: 'change'}],
            },
        };
    },
    created() {
        this.init();
        this.getInfo();
        this.loadMine();
        this.loadWorkers();
        this.loadOrders();
    },
    methods: {
        async loadWorkers() {
            this.directoryLoading = true;
            try { const r = await request.get('/worker/directory'); if (r.code === '0') this.workers = r.data || []; else ElMessage.error(r.msg); }
            catch (e) { ElMessage.error('维修工联系方式加载失败'); } finally { this.directoryLoading = false; }
        },
        async loadOrders() {
            this.ordersLoading = true;
            try { const r = await request.get('/repair/find/' + encodeURIComponent(this.username), {params: {pageNum: this.ordersPage, pageSize: 10}}); if (r.code === '0') { this.orders = r.data.records || []; this.ordersTotal = r.data.total; } else ElMessage.error(r.msg); }
            catch (e) { ElMessage.error('报修记录加载失败'); } finally { this.ordersLoading = false; }
        },
        init() {
            const user = JSON.parse(sessionStorage.getItem("user"));
            this.name = user.name;
            this.username = user.username;
            this.form.repairer = this.name;
        },
        getInfo() {
            request.get("/room/getMyRoom/" + this.username).then((res) => {
                if (res.code === "0") {
                    this.form.dormBuildId = res.data.dormBuildId;
                    this.form.dormRoomId = res.data.dormRoomId;
                } else {
                    ElMessage({message: res.msg, type: "error"});
                }
            });
        },
        resetApplyFields(keepAnalysis = false) {
            if (this.photoBusy) return;
            this.form.title = "";
            this.form.content = "";
            this.form.beforePhoto = '';
            this.form.orderBuildTime = "";
            if (keepAnalysis !== true) this.aiResult = null;
            this.clearApplicationDraft();
            this.$nextTick(() => {
                this.$refs.form?.clearValidate();
            });
        },
        save() {
            if (this.manualLoading || this.aiLoading || this.photoBusy) return;
            this.$refs.form.validate((valid) => {
                if (!valid) return;
                this.manualLoading = true;
                request.post("/repair/add", this.form).then((res) => {
                    if (res.code === "0") {
                        ElMessage({message: "报修提交成功", type: "success"});
                        this.resetApplyFields();
                        this.ordersPage = 1;
                        this.loadOrders();
                    } else {
                        ElMessage({message: res.msg, type: "error"});
                    }
                }).catch(() => {
                    ElMessage({message: "人工报修提交失败，请稍后重试", type: "error"});
                }).finally(() => {
                    this.manualLoading = false;
                });
            });
        },
        analyzeAndSubmit() {
            if (this.photoBusy || this.manualLoading || this.aiLoading) return;
            if (!this.form.beforePhoto) return ElMessage.warning('请先拍摄并上传现场照片');
            if (!this.form.title || !this.form.content || this.form.content.trim().length < 4) {
                ElMessage({message: "请填写标题和至少 4 个字的问题描述", type: "warning"});
                return;
            }
            if (this.aiLoading) return;
            this.aiLoading = true;
            request.post("/repair/ai/analyze", {
                title: this.form.title,
                description: this.form.content,
                beforePhoto: this.form.beforePhoto,
            }).then((res) => {
                if (res.code === "0") {
                    this.aiResult = res.data.analysis;
                    this.resetApplyFields(true);
                    ElMessage({message: "AI 分析完成，申请已提交宿管审核", type: "success"});
                    this.loadMine();
                } else {
                    ElMessage({message: res.msg || "AI 服务暂不可用，可直接提交人工报修", type: "warning"});
                }
            }).catch(() => {
                ElMessage({message: "AI 服务暂不可用，可直接提交人工报修", type: "warning"});
            }).finally(() => {
                this.aiLoading = false;
            });
        },
        loadMine() {
            request.get("/repair/ai/mine").then((res) => {
                if (res.code === "0") this.myRequests = res.data || [];
            });
        },
        confidencePercent(value) {
            return `${Math.round((Number(value) || 0) * 100)}%`;
        },
        urgencyName(value) {
            return {EMERGENCY: "紧急", HIGH: "高", NORMAL: "普通", LOW: "低"}[value] || value;
        },
        urgencyTag(value) {
            return {EMERGENCY: "danger", HIGH: "warning", NORMAL: "", LOW: "info"}[value] || "info";
        },
        requestStatusName(value) {
            return {PENDING_REVIEW: "待审核", CONFIRMED: "已确认", REJECTED: "已拒绝"}[value] || value;
        },
        requestStatusType(value) {
            return {PENDING_REVIEW: "warning", CONFIRMED: "success", REJECTED: "danger"}[value] || "info";
        },
        submitFeedback(requestId, rating) {
            request.post("/repair/ai/feedback", {request_id: requestId, rating}).then((res) => {
                ElMessage({
                    message: res.code === "0" ? "感谢反馈" : res.msg,
                    type: res.code === "0" ? "success" : "error",
                });
            });
        },
        openDownFeedback(requestId) {
            this.feedbackForm = {request_id: requestId, rating: "DOWN", reason: "", expected_category: "", comment: ""};
            this.feedbackDialog = true;
        },
        submitDownFeedback() {
            if (!this.feedbackForm.reason) {
                ElMessage({message: "请选择错误类型", type: "warning"});
                return;
            }
            request.post("/repair/ai/feedback", this.feedbackForm).then((res) => {
                if (res.code === "0") {
                    ElMessage({message: "感谢反馈，我们会据此改进", type: "success"});
                    this.feedbackDialog = false;
                } else {
                    ElMessage({message: res.msg, type: "error"});
                }
            });
        },
    },
};
