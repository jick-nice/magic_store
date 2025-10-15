<template>
  <div :style="containerStyle">
    <slot></slot>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  dir: {
    type: String,
    default: 'row'
  },
  ali: {
    type: String,
    default: 'flex-start'
  },
  jus: {
    type: String,
    default: 'flex-start'
  },
  gap: {
    type: String,
    default: '0'
  },
  wrap: {
    type: String,
    default: 'nowrap'
  },
  height: {
    type: String,
    default: 'auto'
  },
  width: {
    type: String,
    default: 'auto'
  },
  margin: {
    type: String,
    default: '0'
  },
  padding: {
    type: String,
    default: '0'
  },
  flex: {
    type: String,
    default: '0'
  },
  border: {
    type: String,
    default: 'none'
  },
  borderR: {
    type: String,
    default: '0'
  },
  back: {
    type: String,
    default: 'none'
  }
})

const containerStyle = computed(() => ({
  display: 'flex',
  flexDirection: props.dir,
  alignItems: props.ali,
  justifyContent: props.jus,
  gap: props.gap,
  flexWrap: props.wrap,
  height: props.height,
  width: props.width,
  margin: props.margin,
  padding: props.padding,
  flex: props.flex,
  border: props.border,
  borderRadius: props.borderR,
  background: props.back
}))
</script>

<style scoped></style>