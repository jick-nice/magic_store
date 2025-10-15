<template>
    <div class="mission-view">
        <el-container>
            <el-header style="padding: 0;">
                <Header />
            </el-header>
            <el-container>
                <el-aside width="36vh" class="aside-scrollable">
                    <Menu @category-selected="handleCategorySelected" />
                </el-aside>
                <el-main class="main-scrollable">
                    <div class="top-container">
                        <div v-if="isSingleCategory"
                            class="w-full bg-gradient-to-r from-gray-50 via-white to-gray-50 shadow-lg py-4 relative overflow-hidden px-3">
                            <div
                                class="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-[#3a634d] via-[#579572] to-[#3a634d]">
                            </div>
                            <div class="max-w-7xl mx-auto px-8">
                                <div
                                    class="flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
                                    <!-- 赏金筛选 -->
                                    <div class="flex flex-col md:flex-row items-start md:items-center gap-4 md:gap-6">
                                        <span class="text-gray-700 font-semibold text-lg flex items-center">
                                            <el-icon class="text-[#3a634d] mr-2">
                                                <Sort />
                                            </el-icon>
                                            赏金排序
                                        </span>
                                        <div class="flex items-center gap-3">
                                            <button :class="{
                                                'bg-white/70 text-gray-500 shadow-sm': !priceSort || priceSort !== 'asc',
                                                'bg-gradient-to-r from-[#3a634d] to-[#579572] text-white shadow-lg': priceSort === 'asc'
                                            }" class="rounded-button px-4 py-2 flex items-center gap-2 transition-all duration-500 hover:scale-105 hover:shadow-lg backdrop-blur-sm"
                                                @click="priceSort = priceSort === 'asc' ? '' : 'asc'">
                                                <el-icon>
                                                    <SortUp />
                                                </el-icon>
                                                <span class="whitespace-nowrap font-medium">赏金升序</span>
                                            </button>
                                            <button :class="{
                                                'bg-white/70 text-gray-500 shadow-sm': !priceSort || priceSort !== 'desc',
                                                'bg-gradient-to-r from-[#3a634d] to-[#579572] text-white shadow-lg': priceSort === 'desc'
                                            }" class="rounded-button px-4 py-2 flex items-center gap-2 transition-all duration-500 hover:scale-105 hover:shadow-lg backdrop-blur-sm"
                                                @click="priceSort = priceSort === 'desc' ? '' : 'desc'">
                                                <el-icon>
                                                    <SortDown />
                                                </el-icon>
                                                <span class="whitespace-nowrap font-medium">赏金降序</span>
                                            </button>
                                        </div>
                                    </div>

                                    <!-- 时间限制筛选 -->
                                    <div class="flex flex-col md:flex-row items-start md:items-center gap-4 md:gap-6">
                                        <span class="text-gray-700 font-semibold text-lg flex items-center">
                                            <el-icon class="text-[#3a634d] mr-2">
                                                <Timer />
                                            </el-icon>
                                            时间限制
                                        </span>
                                        <div class="flex flex-wrap gap-3">
                                            <button v-for="(label, value) in timeLimitMap" :key="value" :class="[
                                                'rounded-button px-4 py-2 transition-all duration-500 hover:scale-105 hover:shadow-lg backdrop-blur-sm',
                                                timeLimit === value
                                                    ? 'bg-gradient-to-r from-[#3a634d] to-[#579572] text-white shadow-lg'
                                                    : 'bg-white/70 text-gray-500 shadow-sm'
                                            ]" @click="timeLimit = timeLimit === value ? '' : value">
                                                <span class="whitespace-nowrap font-medium">{{ label }}</span>
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <!-- 装饰元素 -->
                            <div
                                class="absolute top-1/2 right-0 transform -translate-y-1/2 w-20 h-20 bg-gradient-to-l from-[#579572]/20 to-transparent rounded-full blur-2xl">
                            </div>
                        </div>
                        <div v-if="!isSingleCategory" class="action-buttons">
                            <div class="flex items-center space-x-2">
                                <el-image :src="require('@/components/images/mission.png')"
                                    style="width: 20px; height: 20px;" />
                                <span
                                    class="text-lg font-medium bg-clip-text text-transparent bg-gradient-to-r from-gray-700 to-gray-900">
                                    悬赏任务
                                </span>
                            </div>
                            <div class="flex items-center space-x-4">
                                <button
                                    class="rounded-button whitespace-nowrap px-4 py-2 bg-gradient-to-r from-gray-800 to-gray-900 hover:from-gray-900 hover:to-black text-white font-medium text-sm transition-all duration-300 transform hover:scale-105 shadow-lg hover:shadow-xl flex items-center space-x-2"
                                    @click="postMission">
                                    <el-icon>
                                        <Plus />
                                    </el-icon>
                                    <span>发布悬赏</span>
                                </button>
                                <button
                                    class="rounded-button whitespace-nowrap px-4 py-2 bg-gradient-to-r from-gray-100 to-white hover:from-gray-200 hover:to-gray-100 text-gray-900 font-medium text-sm border border-gray-300 transition-all duration-300 transform hover:scale-105 shadow-md hover:shadow-lg flex items-center space-x-2"
                                    @click="viewMyMissions">
                                    <el-icon>
                                        <Document />
                                    </el-icon>
                                    <span>我的悬赏</span>
                                </button>
                            </div>
                        </div>
                    </div>
                    <MissionsView :missions="missions" 
                        :loading="loading" 
                        @accept="handleAcceptMission" />

                    <PostMission :visible="showPostDialog" @close="showPostDialog = false"
                        @submit="handleMissionSubmit" />
                    <MyMissions v-if="showMyMissionsDialog" @close="showMyMissionsDialog = false" />
                </el-main>
            </el-container>
        </el-container>
    </div>
</template>

<script>
import { Plus, Document, Sort, SortUp, SortDown, Timer } from '@element-plus/icons-vue'
import PostMission from '../components/PostMission.vue'
import MyMissions from '../components/MyMissions.vue'
import Header from '../components/Header.vue'
import Menu from '../components/Menu.vue'
import MissionsView from '../components/MissionsView.vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

export default {
    name: 'MissionView',
    components: {
        Plus,
        Document,
        PostMission,
        MissionsView,
        MyMissions,
        Header,
        Menu,
        Sort,
        SortUp,
        SortDown,
        Timer
    },
    data() {
        return {
            priceSort: '', // 赏金排序
            timeLimit: '', // 时间限制
            missions: [],
            selectedCategory: null,
            isSingleCategory: false,
            loading: true,
            pageSize: 24, // 单分类模式的页面大小
            currentPage: 1,
            showPostDialog: false,
            showMyMissionsDialog: false,
            timeLimitMap: {
                '30': '30分钟内',
                '60': '1小时内',
                '120': '2小时内',
                '1440': '24小时内'
            }
        }
    },
    methods: {
        handleCategorySelected(category) {
            this.selectedCategory = category
            this.isSingleCategory = true
            this.fetchMissions()
        },

        async fetchMissions() {
            try {
                this.loading = true
                const response = await request({
                    url: '/missions',
                    method: 'get',
                    params: {
                        page: this.currentPage - 1,
                        size: this.pageSize,
                        category: this.selectedCategory,
                        priceSort: this.priceSort,
                        timeLimit: this.timeLimit
                    }
                })

                if (response.content) {
                    this.missions = response.content
                    this.total = response.totalElements
                }
            } catch (error) {
                console.error('获取悬赏列表失败:', error)
                ElMessage.error('获取悬赏列表失败')
            } finally {
                this.loading = false
            }
        },

        postMission() {
            this.showPostDialog = true
        },

        viewMyMissions() {
            this.showMyMissionsDialog = true
        },

        handleMissionSubmit() {
            this.fetchMissions()
        },

        async handleAcceptMission(mission) {
            try {
                await request({
                    url: `/missions/${mission.id}/accept`,
                    method: 'post'
                })
                ElMessage.success('接取任务成功')
                this.fetchMissions()
            } catch (error) {
                console.error('接取任务失败:', error)
                ElMessage.error(error.response?.data?.message || '接取任务失败')
            }
        }
    },
    watch: {
        priceSort() {
            this.fetchMissions()
        },
        timeLimit() {
            this.fetchMissions()
        }
    },
    mounted() {
        this.fetchMissions()
    }
}
</script>

<style scoped>
.mission-view {
    height: 100vh;
    background-color: white;
}

.aside-scrollable {
    overflow-y: auto;
    height: calc(100vh - 60px);
    background-color: white;
    border-right: 1px solid #f0f0f0;
}

.main-scrollable {
    overflow-y: auto;
    height: calc(100vh - 60px);
    background-color: white;
    padding: 20px;
}

.top-container {
    display: flex;
    flex-direction: row;
    align-content: center;
    border-bottom: solid 1px rgba(0, 0, 0, 0.1);
    padding-bottom: 12px;
}

.filter-container {
    display: flex;
    flex-direction: column;
    gap: 12px;
    width: 100%;
}

.filter-group {
    display: flex;
    flex-direction: row;
    gap: 8px;
}

.button-group {
    display: flex;
    gap: 8px;
}

.filter-button {
    padding: 6px 12px;
    border: 1px solid #dcdfe6;
    background: white;
    border-radius: 4px;
    font-size: 13px;
    cursor: pointer;
    transition: all 0.3s;
    color: #606266;
}

.filter-button:hover {
    color: rgb(16, 137, 16);
    border-color: rgb(16, 137, 16);
}

.filter-button.active {
    background: rgb(16, 137, 16);
    color: white;
    border-color: rgb(16, 137, 16);
}

.action-buttons {
    display: flex;
    flex-direction: row;
    justify-content: space-between;
    gap: 12px;
    margin-left: 0;
    width: 100%;
}

.action-button {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: center;
    gap: 4px;
    padding: 4px;
    border-radius: 4px;
    font-size: 14px;
    transition: all 0.3s;
    min-width: 100px;
    height: 40px;
    border: 1px solid rgba(0, 0, 0, 0.5);
}

.action-button:hover {
    background-color: rgba(0, 0, 0, 0.1);
}

.action-button.post-button {
    background-color: #000;
    color: #fff;
    border: 1px solid #000;
}

.action-button.post-button:hover {
    background-color: #333;
}

.action-button.my-items-button {
    background-color: white;
    color: #000;
    border: 1px solid rgba(0, 0, 0, 0.5);
}

.action-button.my-items-button:hover {
    background-color: rgb(245, 245, 245);
    border-color: rgb(16, 137, 16);
    color: rgb(16, 137, 16);
}

.show_part {
    margin-bottom: 20px;
    background-color: #fff;
    border-radius: 4px;
}

.show_part_title {
    padding: 16px;
    box-shadow: rgba(33, 35, 38, 0.1) 0px 10px 10px -10px;
}

.loading-placeholder {
    padding: 20px;
}

.see_all {
    cursor: pointer;
}

.see_all:hover {
    color: rgb(16, 137, 16) !important;
}

.back-icon {
    cursor: pointer;
}

.back-icon:hover {
    color: rgb(16, 137, 16);
}

.but {
    width: 24px;
    height: 24px;
    border-radius: 24px;
    background-color: rgb(245, 245, 245);
    display: flex;
    justify-content: center;
    align-items: center;
    cursor: pointer;
}

.but:hover {
    background-color: rgb(235, 235, 235);
}

.but1 {
    width: 24px;
    height: 24px;
    border-radius: 24px;
    background-color: rgb(245, 245, 245);
    display: flex;
    justify-content: center;
    align-items: center;
    cursor: pointer;
}

.but1:hover {
    background-color: rgb(235, 235, 235);
}

.but_img {
    width: 12px;
    height: 12px;
}


.pagination-container {
    position: absolute;
    bottom: 10px;
    width: calc(100% - 32vh);
    /* 左侧菜单宽度 */
    padding: 20px 0;
    display: flex;
    justify-content: center;
}

.pagination {
    --el-pagination-hover-color: rgb(16, 137, 16);
    --el-pagination-button-color: #000;
    --el-pagination-button-disabled-color: #999;
    --el-pagination-button-bg-color: #fff;
    --el-pagination-button-size: 28px;
    --el-pagination-button-margin: 0 4px;
    --el-pagination-button-border-radius: 2px;
    --el-pagination-hover-bg-color: #f4f4f5;
}

.mission-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 20px;
    padding: 20px;
}

.mission-card {
    width: 100%;
    background: white;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    transition: all 0.3s;
    cursor: pointer;
}

.mission-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
}

.mission-image {
    width: 100%;
    height: 200px;
    object-fit: cover;
}

.mission-info {
    padding: 12px;
}

.mission-title {
    font-size: 16px;
    font-weight: bold;
    color: #333;
    margin-bottom: 8px;
}

.mission-details {
    display: flex;
    align-items: center;
    gap: 12px;
}

.mission-reward {
    color: #ff4d4f;
    font-weight: bold;
}

.mission-type {
    color: #666;
    font-size: 14px;
}

.time-limit {
    padding: 2px 8px;
    border-radius: 4px;
    font-size: 12px;
}

.time-limit.urgent {
    background-color: rgba(255, 77, 79, 0.1);
    color: #ff4d4f;
}

.time-limit.normal {
    background-color: rgba(250, 173, 20, 0.1);
    color: #faad14;
}

.time-limit.flexible {
    background-color: rgba(16, 137, 16, 0.1);
    color: rgb(16, 137, 16);
}

.rounded-button {
    border-radius: 9999px;
}

button {
    backdrop-filter: blur(8px);
    -webkit-backdrop-filter: blur(8px);
}

button:hover {
    transform: translateY(-2px);
}
</style>
