import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import store from './store';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import './index.css';
import './output.css';
import Header from '@/components/Header.vue';
import Menu from '@/components/Menu.vue';
import TextView from '@/components/TextView.vue';
import LineView from '@/components/LineView.vue';
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { eventBus } from './utils/eventBus';
import dayjs from 'dayjs';

const app = createApp(App);
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}
// 配置Element Plus的主题
app.use(ElementPlus, {
    zIndex: 3000,
    locale: 'zh-cn',
});

// 修改Element Plus的CSS变量
document.documentElement.style.setProperty('--el-color-primary', 'rgb(16, 137, 16)');
document.documentElement.style.setProperty('--el-color-primary-light-3', 'rgb(67, 160, 67)');
document.documentElement.style.setProperty('--el-color-primary-light-5', 'rgb(118, 183, 118)');
document.documentElement.style.setProperty('--el-color-primary-light-7', 'rgb(169, 207, 169)');
document.documentElement.style.setProperty('--el-color-primary-light-8', 'rgb(194, 219, 194)');
document.documentElement.style.setProperty('--el-color-primary-light-9', 'rgb(220, 231, 220)');
document.documentElement.style.setProperty('--el-color-primary-dark-2', 'rgb(13, 110, 13)');

app.use(store);
app.use(router);
app.use(eventBus);
app.component('HeaderView', Header);
app.component('MenuView', Menu);
app.component('TextView', TextView);
app.component('LineView', LineView);

// 全局配置 dayjs
app.config.globalProperties.$dayjs = dayjs;

app.mount('#app');