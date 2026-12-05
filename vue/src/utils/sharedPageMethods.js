import request from '@/utils/request';
import { ElMessage } from 'element-plus';
export const initializePagedView = function created() {
  this.load();
  this.loading = true;
  setTimeout(() => {
    this.loading = false;
  }, 1000);
};
export const createPageLoader = (basePath) =>
  async function load() {
    request
      .get(basePath + '/find', {
        params: {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          search: this.search,
        },
      })
      .then((res) => {
        console.log(res);
        this.tableData = res.data.records;
        this.total = res.data.total;
        this.loading = false;
      });
  };
export const createPageResetHandler = (basePath) =>
  function reset() {
    this.search = '';
    request
      .get(basePath + '/find', {
        params: {
          pageNum: 1,
          pageSize: this.pageSize,
          search: this.search,
        },
      })
      .then((res) => {
        console.log(res);
        this.tableData = res.data.records;
        this.total = res.data.total;
        this.loading = false;
      });
  };
export const editBasicRecord = function handleEdit(row) {
  this.judge = true;
  this.dialogVisible = true;
  this.$nextTick(() => {
    this.$refs.form.resetFields();
    this.form = JSON.parse(JSON.stringify(row));
    this.disabled = true;
  });
};
export const createDeleteHandler = (basePath) =>
  function handleDelete(id) {
    console.log(id);
    request.delete(basePath + '/delete/' + id).then((res) => {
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
  };
export const addAccountRecord = function add() {
  this.dialogVisible = true;
  this.$nextTick(() => {
    this.$refs.form.resetFields();
    this.judgeAddOrEdit = false;
    this.editDisplay = {
      display: 'none',
    };
    this.disabled = false;
    this.form = {};
    this.judge = false;
  });
};
export const togglePasswordEditing = function EditPass() {
  if (this.editJudge) {
    this.showpassword = false;
    this.display = {
      display: 'flex',
    };
    this.disabled = false;
    this.editJudge = false;
  } else {
    this.showpassword = true;
    this.display = {
      display: 'none',
    };
    this.editJudge = true;
    this.disabled = true;
  }
};
export const editAccountRecord = function handleEdit(row) {
  this.judge = true;
  this.dialogVisible = true;
  this.$nextTick(() => {
    this.$refs.form.resetFields();
    this.form = JSON.parse(JSON.stringify(row));
    this.judgeAddOrEdit = true;
    this.editDisplay = {
      display: 'block',
    };
    this.disabled = true;
  });
};
export const createAsyncDeleteHandler = (basePath) =>
  async function handleDelete(username) {
    console.log(username);
    request.delete(basePath + '/delete/' + username).then((res) => {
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
  };
export const createValidatedSaveHandler = (basePath) =>
  function save() {
    this.$refs.form.validate(async (valid) => {
      if (valid) {
        if (this.judge === false) {
          await request.post(basePath + '/add', this.form).then((res) => {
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
          await request.put(basePath + '/update', this.form).then((res) => {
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
  };
