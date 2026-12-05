<template>
  <div class="repair-photos">
    <section
      v-for="item in photos"
      :key="item.label"
      ><h4>{{ item.label }}</h4
      ><el-image
        v-if="item.name"
        :src="url(item.name)"
        :preview-src-list="[url(item.name)]"
        fit="cover"
      /><span
        v-else
        class="empty"
        >暂无照片</span
      ></section
    >
  </div>
</template>
<script>
export default {
  name: 'RepairPhotos',
  props: { beforePhoto: String, afterPhoto: String },
  computed: {
    photos() {
      return [
        { label: '报修现场', name: this.beforePhoto },
        { label: '维修后照片', name: this.afterPhoto },
      ];
    },
  },
  methods: {
    url(name) {
      return '/api/repair/photos/' + encodeURIComponent(name);
    },
  },
};
</script>
<style scoped>
.repair-photos {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin: 16px 0;
}
.el-image {
  width: 100%;
  height: 180px;
  border-radius: 8px;
}
.empty {
  color: #909399;
  font-size: 13px;
}
@media (max-width: 540px) {
  .repair-photos {
    grid-template-columns: 1fr;
  }
}
</style>
