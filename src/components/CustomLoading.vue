<template>
    <div v-if="visible" class="custom-loading-overlay">
        <div class="custom-loading-content">
            <el-image :src="require('@/assets/loading.svg')" alt="Loading" class="custom-loading-icon"
                :style="{ width: iconSize, height: iconSize }" />
            <span v-if="text" class="custom-loading-text"
                :style="{ fontSize: textSize, color: textColor, fontFamily: fontFamily }">
                {{ text }}
            </span>
        </div>
    </div>
</template>

<script>
export default {
    props: {
        visible: {
            type: Boolean,
            default: false,
        },
        icon: {
            type: String,
            default: '@/assets/loading.svg', // 默认图标路径
        },
        text: {
            type: String,
            default: 'Loading...', // 默认加载文本
        },
        textSize: {
            type: String,
            default: '16px', // 默认字体大小
        },
        textColor: {
            type: String,
            default: 'white', // 默认字体颜色
        },
        iconSize: {
            type: String,
            default: '50px', // 默认图标大小
        },
        fontFamily:
        {
            type: String,
            default: 'A',
        },
    },
};
</script>

<style scoped>
.custom-loading-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    /* 半透明背景 */
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 9999;
    /* 确保显示在最前面 */
}

.custom-loading-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    color: white;
}

.custom-loading-icon {
    transition: width 0.3s, height 0.3s;
    /* 平滑的图标大小过渡 */
}

.custom-loading-text {
    margin-top: 10px;
    font-weight: 600;
    /* 加载文字加粗 */
}
</style>