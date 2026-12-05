<template><el-container><span>{{dateFormat(date)}}</span></el-container></template>

<script>export default{name:"clock",data:()=>({date:new Date}),mounted(){let t=this;this.timer=setInterval(function(){t.date=(new Date).toLocaleString()})},methods:{dateFormat(){const t=new Date;return t.getFullYear()+"-"+(t.getMonth()+1<10?"0"+(t.getMonth()+1):t.getMonth()+1)+"-"+(t.getDate()<10?"0"+t.getDate():t.getDate())+" "+(t.getHours()<10?"0"+t.getHours():t.getHours())+":"+(t.getMinutes()<10?"0"+t.getMinutes():t.getMinutes())+":"+(t.getSeconds()<10?"0"+t.getSeconds():t.getSeconds())}}};</script>
