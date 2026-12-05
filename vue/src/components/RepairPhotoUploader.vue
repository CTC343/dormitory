<template>
  <div class="photo-uploader">
    <div
      v-if="modelValue"
      class="preview"
      ><el-image
        :src="photoUrl(modelValue)"
        :preview-src-list="[photoUrl(modelValue)]"
        fit="cover"
      /><el-button
        size="small"
        :disabled="busy || disabled"
        @click="$emit('update:modelValue', '')"
        >移除</el-button
      ></div
    >
    <label
      class="upload-button"
      :class="{ disabled: busy || disabled }"
    >
      {{ busy ? '照片上传中…' : modelValue ? '重新拍照 / 选择照片' : label }}
      <input
        type="file"
        accept="image/jpeg,image/png"
        capture="environment"
        :disabled="busy || disabled"
        @change="upload"
      />
    </label>
    <small>手机可拍照，电脑可选择现场照片；支持 JPG / PNG，每张不超过 2MB。</small>
  </div>
</template>
<script>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
export default {
  name: 'RepairPhotoUploader',
  props: {
    modelValue: String,
    purpose: { type: String, default: 'BEFORE' },
    label: { type: String, default: '拍摄 / 上传现场照片' },
    disabled: Boolean,
  },
  emits: ['update:modelValue', 'busy'],
  data: () => ({ busy: false }),
  methods: {
    photoUrl(name) {
      return '/api/repair/photos/' + encodeURIComponent(name);
    },
    async upload(event) {
      const file = event.target.files[0];
      event.target.value = '';
      if (!file) return;
      if (!['image/jpeg', 'image/png'].includes(file.type) || file.size > 2 * 1024 * 1024)
        return ElMessage.warning('请选择 2MB 以内的 JPG 或 PNG 照片');
      this.busy = true;
      this.$emit('busy', true);
      try {
        const data = new FormData();
        data.append('file', file);
        data.append('purpose', this.purpose);
        const r = await request.post('/repair/photos', data);
        if (r.code !== '0') return ElMessage.error(r.msg);
        this.$emit('update:modelValue', r.data);
      } catch (e) {
        ElMessage.error('照片上传失败，请重新上传');
      } finally {
        this.busy = false;
        this.$emit('busy', false);
      }
    },
  },
};
</script>
<style scoped>
.photo-uploader {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
}
.upload-button {
  position: relative;
  display: inline-block;
  padding: 10px 18px;
  border: 1px dashed #23b7a4;
  border-radius: 8px;
  color: #0b756a;
  background: #f2fcfa;
  cursor: pointer;
}
.upload-button:focus-within {
  outline: 2px solid #23b7a4;
}
.upload-button input {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
}
.disabled {
  opacity: 0.6;
  cursor: wait;
}
small {
  color: var(--text-secondary);
  line-height: 1.5;
}
.preview {
  display: flex;
  align-items: center;
  gap: 12px;
}
.preview .el-image {
  width: 140px;
  height: 105px;
  border-radius: 8px;
}
</style>
