import request from "@/utils/request";
import {createStudentApplicationDraft} from '@/utils/studentApplicationDraft';

const {ElMessage} = require("element-plus");

export default {
    name: "ApplyChangeRoom",
    mixins: [createStudentApplicationDraft({name: 'room-change', fields: ['towardsRoomId', 'towardsBedId'], extras: ['selectedBuild']})],
    data() {
        const checkRoomState = (rule, value, callback) => {
            if (typeof value !== "number") {
                callback(new Error("请输入正确的房间号"));
                return;
            }
            this.dormRoomId = value;
            request.get("/room/availability/" + value).then((result) => {
                if (result.code !== "0") {
                    callback(new Error(result.msg));
                    return;
                }
                callback();
            });
        };
        const checkBedState = (rule, value, callback) => {
            if (typeof value !== "number") {
                callback(new Error("请输入正确的床位号"));
                return;
            }
            if (!this.dormRoomId) {
                callback(new Error("请先填写目标房间号"));
                return;
            }
            request.get("/room/availability/" + this.dormRoomId + "/" + value).then((res) => {
                if (res.code === "0") {
                    callback();
                } else {
                    callback(new Error(res.msg));
                }
            });
        };
        return {
            dormRoomId: 0,
            vacancies: [],
            selectedBuild: '',
            vacanciesLoading: false,
            form: {
                username: "",
                name: "",
                currentRoomId: "",
                currentBedId: "",
                towardsRoomId: "",
                towardsBedId: "",
                applyTime: "",
            },
            rules: {
                username: [{required: true, message: "请填写学号", trigger: "blur"}],
                name: [{required: true, message: "请填写姓名", trigger: "blur"}],
                currentRoomId: [{required: true, message: "未获取到当前房间号", trigger: "blur"}],
                currentBedId: [{required: true, message: "未获取到当前床位号", trigger: "blur"}],
                towardsRoomId: [{required: true, validator: checkRoomState, trigger: "blur"}],
                towardsBedId: [{required: true, validator: checkBedState, trigger: "blur"}],
            },
        };
    },
    created() {
        this.dormRoomId = this.form.towardsRoomId || 0;
        this.init();
        this.loadVacancies();
    },
    computed: {
        vacancyBuildings() { return [...new Set(this.vacancies.map(row => row.dormBuildId))]; },
        visibleVacancies() { return this.vacancies.filter(row => !this.selectedBuild || row.dormBuildId === this.selectedBuild); },
    },
    methods: {
        async loadVacancies() {
            this.vacanciesLoading = true;
            try {
                const res = await request.get('/room/vacancies');
                if (res.code === '0') this.vacancies = res.data || [];
                else ElMessage.error(res.msg);
            } finally { this.vacanciesLoading = false; }
        },
        selectBed(row, bed) {
            if (!row.eligible) return;
            this.form.towardsRoomId = row.dormRoomId;
            this.dormRoomId = row.dormRoomId;
            this.form.towardsBedId = bed;
            this.$refs.form.clearValidate(['towardsRoomId', 'towardsBedId']);
        },
        init() {
            const user = JSON.parse(sessionStorage.getItem("user"));
            this.form.username = user.username;
            this.form.name = user.name;
            request.get("/room/getMyRoom/" + this.form.username).then((res) => {
                if (res.code === "0") {
                    this.form.currentRoomId = res.data.dormRoomId;
                    this.form.currentBedId = res.data.ownBedNumber;
                } else {
                    ElMessage({message: res.msg, type: "error"});
                }
            });
        },
        resetApplyFields() {
            this.form.towardsRoomId = "";
            this.form.towardsBedId = "";
            this.form.applyTime = "";
            this.dormRoomId = 0;
            this.selectedBuild = '';
            this.clearApplicationDraft();
            this.$nextTick(() => {
                this.$refs.form?.clearValidate();
            });
        },
        save() {
            this.$refs.form.validate((valid) => {
                if (!valid) return;
                request.post("/adjustRoom/add", this.form).then((res) => {
                    if (res.code === "0") {
                        ElMessage({message: "申请提交成功", type: "success"});
                        this.resetApplyFields();
                        this.loadVacancies();
                    } else {
                        ElMessage({message: res.msg, type: "error"});
                    }
                });
            });
        },
    },
};
