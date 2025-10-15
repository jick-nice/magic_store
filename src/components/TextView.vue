<template>
    <span :style="textStyle" :title="title">
        <slot></slot>
    </span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
    size: {
        type: String,
        default: '14px'
    },
    color: {
        type: String,
        default: '#000000'
    },
    weight: {
        type: String,
        default: 'normal'
    },
    family: {
        type: String,
        default: 'Arial'
    },
    lspace: {
        type: String,
        default: '0px'
    },
    textAlign: {
        type: String,
        default: 'left'
    },
    lineHeight: {
        type: String,
        default: 'normal'
    },
    decoration: {
        type: String,
        default: 'none'
    },
    textOverflow: {
        type: String,
        default: 'ellipsis'
    },
    decorationColor: {
        type: String,
        default: '#000000'
    },
    decorationStyle: {
        type: String,
        default: 'solid'
    },
    margin: {
        type: String,
        default: '0'
    },
    padding: {
        type: String,
        default: '0'
    },
    title: {
        type: String,
        default: ''
    },
    height: {
        type: String,
        default: 'auto'
    },
    width: {
        type: String,
        default: 'auto'
    },
    bgColor: {
        type: String,
        default: 'none'
    },
    borderR: {
        type: String,
        default: '0'
    },
    border: {
        type: String,
        default: 'none'
    }
})

const textStyle = computed(() => ({
    fontSize: props.size,
    color: props.color,
    fontWeight: props.weight,
    fontFamily: props.family,
    letterSpacing: props.lspace,
    textAlign: props.textAlign,
    lineHeight: props.lineHeight,
    textDecoration: props.decoration,
    textOverflow: props.textOverflow,
    whiteSpace: 'nowrap',
    overflow: 'hidden',
    textDecorationColor: props.decorationColor,
    textDecorationStyle: props.decorationStyle,
    margin: props.margin,
    padding: props.padding,
    width: props.width,
    height: props.height,
    backgroundColor: props.bgColor,
    borderRadius: props.borderR,
    border: props.border
}));


</script>

<style scoped></style>
