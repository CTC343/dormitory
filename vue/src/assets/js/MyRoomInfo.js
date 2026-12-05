import request from "@/utils/request";

const {ElMessage} = require("element-plus");

export default {
    name: "MyRoomInfo",
    data() {
        return {
            name: "",
            historyVisible: false,
            historyLoading: false,
            utilityType: 'electric',
            dateRange: [],
            usageHistory: [],
            paymentVisible: false,
            paymentAmount: 10,
            customAmount: null,
            paymentType: 'electric',
            form: {
                username: "",
            },
            room: {
                dormRoomId: "",
                dormBuildId: "",
                floorNum: "",
                maxCapacity: "",
                currentCapacity: "",
                ownBedNumber: "",
                beds: [],
            },
            utilityUsage: {
                electricUsageSum: "0.00",
                waterUsageSum: "0.00",
            },
        };
    },
    created() {
        this.loadUser();
    },
    computed: {
        filteredUsage() {
            return this.usageHistory.filter(row => {
                const day = (row.collectTime || '').slice(0, 10);
                return !this.dateRange || this.dateRange.length !== 2 ||
                    (day >= this.dateRange[0] && day <= this.dateRange[1]);
            });
        },
        historyTotal() {
            const key = this.utilityType === 'electric' ? 'electricUsage' : 'waterUsage';
            return this.filteredUsage.reduce((sum, row) => sum + Number(row[key] || 0), 0).toFixed(2);
        },
        hasRoom() {
            return Boolean(this.room && this.room.dormRoomId);
        },
        occupancyText() {
            return `${this.room.currentCapacity || 0}/${this.room.maxCapacity || 0} 人入住`;
        },
        beds() {
            const summaries = Array.isArray(this.room.beds) ? this.room.beds : [];
            return summaries.map((bed) => ({
                key: `bed-${bed.bedNumber}`,
                label: `${bed.bedNumber} 号床`,
                value: bed.occupied,
                displayName: bed.mine ? (this.form.name || "我") : (bed.occupied ? "已入住" : ""),
                isMine: Boolean(bed.mine),
            }));
        },
        monthlyElectricUsage() {
            return this.formatUsage(this.utilityUsage.electricUsageSum);
        },
        monthlyWaterUsage() {
            return this.formatUsage(this.utilityUsage.waterUsageSum);
        },
    },
    methods: {
        async openUsage(type) {
            this.utilityType = type;
            this.paymentType = type;
            this.dateRange = [];
            this.usageHistory = [];
            this.historyVisible = true;
            this.historyLoading = true;
            try {
                const res = await request.get('/utility/history/' + this.room.dormRoomId);
                if (res.code === '0') this.usageHistory = res.data || [];
                else ElMessage.error(res.msg);
            } finally { this.historyLoading = false; }
        },
        openPayment() {
            this.paymentAmount = 10;
            this.customAmount = null;
            this.paymentVisible = true;
        },
        confirmPayment() {
            const raw = this.paymentAmount === 'custom' ? this.customAmount : this.paymentAmount;
            if (!/^\d+(\.\d{1,2})?$/.test(String(raw)) || Number(raw) <= 0 || Number(raw) > 10000) {
                ElMessage.warning('请输入 0.01～10000 元的金额，最多两位小数');
                return;
            }
            this.paymentVisible = false;
            ElMessage.success(`模拟${this.paymentType === 'electric' ? '电费' : '水费'}缴纳成功：${Number(raw).toFixed(2)} 元（未实际扣款）`);
        },
        loadUser() {
            const userStr = sessionStorage.getItem("user");
            const applyUser = (user) => {
                if (!user) {
                    return;
                }
                this.form = user;
                this.name = user.username;
                this.getInfo();
            };
            if (userStr && userStr !== "null") {
                applyUser(JSON.parse(userStr));
                return;
            }
            request.get("/main/loadUserInfo").then((res) => {
                if (res.code === "0") {
                    sessionStorage.setItem("user", JSON.stringify(res.data));
                    applyUser(res.data);
                }
            });
        },
        getInfo() {
            request.get("/room/getMyRoom/" + this.name).then((res) => {
                if (res.code === "0") {
                    this.room = res.data;
                    this.loadMonthlyUtility();
                } else {
                    ElMessage({
                        message: res.msg,
                        type: "error",
                    });
                }
            });
        },
        loadMonthlyUtility() {
            if (!this.room.dormRoomId) return;
            request.get("/utility/monthly/" + this.room.dormRoomId).then((res) => {
                if (res.code === "0" && res.data) {
                    this.utilityUsage = res.data;
                } else {
                    ElMessage({
                        message: res.msg,
                        type: "error",
                    });
                }
            });
        },
        formatUsage(value) {
            const numberValue = Number(value);
            if (Number.isNaN(numberValue)) return "0.00";
            return numberValue.toFixed(2);
        },
    },
};
