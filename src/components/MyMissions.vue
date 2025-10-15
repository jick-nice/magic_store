<template>
    <div class="my-missions-dialog">
        <div class="fixed inset-0 bg-black bg-opacity-40" @click="$emit('close')"></div>
        <div class="mission-container fixed-height">
            <div class="header">
                <h2 class="title">我的悬赏任务</h2>
                <el-icon class="close-icon" @click="$emit('close')">
                    <Close />
                </el-icon>
            </div>
            <!-- 状态分类标签页 -->
            <el-tabs v-model="activeTab" class="mission-tabs" @tab-change="handleTabChange">
                <el-tab-pane label="我的接单" name="myall"></el-tab-pane>
                <el-tab-pane label="全部悬赏" name="all"></el-tab-pane>
                <el-tab-pane label="待接取" name="pending"></el-tab-pane>
                <el-tab-pane label="进行中" name="active"></el-tab-pane>
                <el-tab-pane label="已完成" name="completed"></el-tab-pane>
                <el-tab-pane label="已过期" name="timeout"></el-tab-pane>
            </el-tabs>

            <!-- 修改加载状态和列表显示的逻辑 -->
            <div class="mission-list-container">
                <!-- 加载状态 -->
                <div v-if="loading">
                    <el-loading>加载中...</el-loading>
                </div>

                <!-- 空状态 -->
                <el-empty v-else-if="!missions || missions.length === 0" description="暂无数据" />

                <!-- 任务列表 -->
                <div v-else class="mission-list">
                    <div v-for="mission in missions" :key="mission.id" class="mission-card">
                        <div class="mission-header">
                            <div class="mission-title-wrapper">
                                <h3 class="mission-title">{{ mission.title }}</h3>
                                <el-tag :type="getStatusType(mission.status)" size="small" effect="light"
                                    class="status-tag">
                                    {{ getStatusText(mission.status) }}
                                </el-tag>
                            </div>
                            <div class="mission-actions">
                                <!-- 我的发布的悬赏操作按钮 -->
                                <template v-if="activeTab !== 'myall'">
                                    <el-button v-if="mission.status === 'ACTIVE'" type="primary" size="small" plain 
                                        @click="handleEdit(mission)" class="action-btn">
                                        <el-icon><Edit /></el-icon>
                                    </el-button>
                                    <el-button v-if="mission.status === 'ACTIVE'" type="danger" size="small" plain 
                                        @click="handleDelete(mission)" class="action-btn">
                                        <el-icon><Delete /></el-icon>
                                    </el-button>
                                    <el-button v-if="mission.status === 'ACTIVE'" type="info" size="small" plain 
                                        @click="handleToggleVisibility(mission)" class="action-btn">
                                        <el-icon>
                                            <component :is="mission.visibility === 'PUBLIC' ? 'Hide' : 'View'" />
                                        </el-icon>
                                    </el-button>
                                </template>
                            </div>
                        </div>

                        <div class="mission-description">
                            {{ mission.description }}
                        </div>

                        <div class="mission-info">
                            <div class="info-item price">
                                <span class="label">悬赏金额</span>
                                <span class="value">¥{{ mission.price }}</span>
                            </div>
                            <div class="info-item location">
                                <span class="label">任务地点</span>
                                <span class="value">{{ mission.location }}</span>
                            </div>
                            <div class="info-item deadline">
                                <span class="label">{{ mission.timeLimit ? '限时' : '截止日期' }}</span>
                                <span class="value">{{ mission.timeLimit ? `${mission.timeLimit}分钟` :
                                    formatDate(mission.deadline) }}</span>
                            </div>
                        </div>

                        <!-- 修改按钮组 -->
                        <div v-if="activeTab === 'myall'" class="mission-action-buttons">
                            <template v-if="mission.status === 'ACCEPTED'">
                                <button class="custom-button complete" @click="handleComplete(mission)">
                                    <el-icon><Check /></el-icon>
                                    确认完成
                                </button>
                                <button class="custom-button cancel" @click="handleCancel(mission)">
                                    <el-icon><Close /></el-icon>
                                    中途取消
                                </button>
                            </template>
                            <el-tag v-else-if="mission.status === 'COMPLETED'" type="success" effect="plain">
                                已完成
                            </el-tag>
                            <el-tag v-else-if="mission.status === 'TIMEOUT'" type="danger" effect="plain">
                                已超时
                            </el-tag>
                        </div>

                        <!-- 发布者/接取者信息展示逻辑调整 -->
                        <div v-if="activeTab === 'myall'" class="publisher-info">
                            <!-- ... 发布者信息部分保持不变 ... -->
                        </div>
                        <div v-else-if="mission.accepterId" class="accepter-info">
                            <!-- ... 接取者信息部分保持不变 ... -->
                        </div>
                    </div>
                </div>
            </div>

            <!-- 分页 -->
            <div class="pagination-container">
                <el-pagination v-model:current-page="currentPage" :page-size="pageSize" :total="total"
                    layout="prev, pager, next" background @current-change="handleCurrentChange" />
            </div>

            <!-- 添加自定义删除确认对话框 -->
            <div v-if="showDeleteConfirm" class="delete-dialog-overlay">
                <div class="delete-dialog">
                    <div class="delete-dialog-content">
                        <div class="delete-icon">
                            <i class="el-icon-warning">⚠️</i>
                        </div>
                        <h3 class="delete-title">删除悬赏任务</h3>
                        <p class="delete-message">确定要删除该悬赏任务吗？<br>该操作不可撤销。</p>
                        <div class="delete-actions">
                            <button class="cancel-btn" @click="showDeleteConfirm = false">取消</button>
                            <button class="confirm-btn" @click="confirmDelete">确定删除</button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- 将 PostMission 组件移到外层，确保它不会被其他容器样式影响 -->
    <PostMission v-if="showPostMission" :visible="showPostMission" :edit-mode="true" :item-data="editingMission"
        @close="closePostMission" @submit="handleEditSubmit" />
</template>

<script>
import { defineComponent } from 'vue'
import PostMission from './PostMission.vue'
import dayjs from 'dayjs'
import { reactive, onMounted, onUnmounted, toRefs } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { getCurrentInstance } from 'vue'

export default defineComponent({
    name: 'MyMissions',
    components: {
        PostMission,
    },
    emits: ['close', 'submit'],  // 声明组件可能触发的事件
    setup(props, { emit }) {  // 添加 emit 参数
        const { proxy } = getCurrentInstance()
        const eventBus = proxy.$eventBus
        const state = reactive({
            showPostMission: false,
            showDeleteConfirm: false,
            editingMission: null,
            missionToDelete: null,
            activeTab: 'myall',
            currentPage: 1,
            pageSize: 10,
            missions: [],
            total: 0,
            loading: false,
            userEmail: localStorage.getItem('email')
        })

        // 获取任务列表
        const fetchMissions = async () => {
            try {
                state.loading = true;
                state.missions = [];

                let url;
                let params = {
                    page: state.currentPage - 1,
                    size: state.pageSize
                };

                switch (state.activeTab) {
                    case 'myall':
                        url = '/missions/my-accepted';
                        break;
                    case 'all':
                        url = '/missions/my-published';
                        break;
                    case 'pending':
                        url = '/missions/my-published';
                        params.status = 'ACTIVE';
                        break;
                    case 'active':
                        url = '/missions/my-published';
                        params.status = 'IN_PROGRESS';
                        break;
                    case 'completed':
                        url = '/missions/my-published';
                        params.status = 'COMPLETED';
                        break;
                    case 'timeout':
                        url = '/missions/my-published';
                        params.status = 'TIMEOUT';
                        break;
                    default:
                        url = '/missions/my-published';
                }

                const response = await request({
                    url,
                    method: 'get',
                    params
                });

                // 添加详细的调试信息
                console.log('API响应数据:', response);

                // 统一处理响应数据
                if (response) {
                    let missionData;
                    
                    // 处理直接返回的分页数据
                    if (response.content && Array.isArray(response.content)) {
                        missionData = response;
                    }
                    // 处理包装在 data 中的分页数据
                    else if (response.data?.content && Array.isArray(response.data.content)) {
                        missionData = response.data;
                    }
                    // 处理直接返回的数组数据
                    else if (Array.isArray(response)) {
                        missionData = {
                            content: response,
                            totalElements: response.length
                        };
                    }
                    // 处理包装在 data 中的数组数据
                    else if (Array.isArray(response.data)) {
                        missionData = {
                            content: response.data,
                            totalElements: response.data.length
                        };
                    }

                    if (missionData) {
                        state.missions = missionData.content;
                        state.total = missionData.totalElements || 0;
                        console.log('处理后的数据:', {
                            missions: state.missions,
                            total: state.total
                        });
                    }
                }

            } catch (error) {
                console.error('获取任务列表失败:', error);
                if (error.response?.status === 401) {
                    // 如果是认证失败，不显示错误消息，直接返回
                    return;
                }
                ElMessage.error('获取列表失败');
            } finally {
                state.loading = false;
            }
        }

        // 监听标签页变化
        const handleTabChange = () => {
            state.currentPage = 1;
            fetchMissions();
        }

        // 监听分页变化
        const handleCurrentChange = (page) => {
            state.currentPage = page;
            fetchMissions();
        }

        // 确认完成任务
        const handleComplete = async (mission) => {
            try {
                const response = await request({
                    url: `/missions/${mission.id}/complete`,
                    method: 'put'
                });

                if (response) {
                    ElMessage.success('任务已完成');
                    await fetchMissions();
                }
            } catch (error) {
                console.error('确认完成失败:', error);
                ElMessage.error('确认失败');
            }
        }

        // 删除任务
        const handleDelete = (mission) => {
            state.missionToDelete = mission;
            state.showDeleteConfirm = true;
        }

        // 确认删除
        const confirmDelete = async () => {
            if (!state.missionToDelete) return;
            try {
                const response = await request({
                    url: `/missions/${state.missionToDelete.id}`,
                    method: 'delete'
                });

                if (response) {
                    state.showDeleteConfirm = false;
                    state.missionToDelete = null;
                    // 触发删除事件
                    eventBus.emit('mission-deleted');
                    // 同时触发刷新事件
                    eventBus.emit('refreshMissions');
                    ElMessage.success('删除成功');
                    // 刷新当前列表
                    await fetchMissions();
                }
            } catch (error) {
                console.error('删除失败:', error);
                ElMessage.error('删除失败');
            }
        }

        // 切换任务可见性
        const handleToggleVisibility = async (mission) => {
            try {
                const newVisibility = mission.visibility === 'PUBLIC' ? 'PRIVATE' : 'PUBLIC'
                await request({
                    url: `/missions/${mission.id}/visibility`,
                    method: 'put',
                    data: { visibility: newVisibility }
                })
                
                mission.visibility = newVisibility
                eventBus.emit('refreshMissions')
                ElMessage.success('修改可见性成功')
            } catch (error) {
                console.error('修改可见性失败:', error)
                ElMessage.error('修改可见性失败')
            }
        }

        // 中途取消任务
        const handleCancel = async (mission) => {
            try {
                const response = await request({
                    url: `/missions/${mission.id}/cancel`,
                    method: 'put'
                });

                if (response) {
                    ElMessage.success('已取消任务');
                    await fetchMissions();
                }
            } catch (error) {
                console.error('取消失败:', error);
                ElMessage.error('取消失败');
            }
        }

        // 编辑悬赏
        const handleEdit = (mission) => {
            state.editingMission = {
                id: mission.id,
                title: mission.title,
                amount: mission.price,
                deadline: mission.deadline,
                location: mission.location,
                content: mission.description,
                contact: mission.publisherContact,
                contactType: mission.publisherContactType,
                image: mission.images?.[0]
            };
            state.showPostMission = true;
        }

        // 关闭编辑弹窗
        const closePostMission = () => {
            state.showPostMission = false;
            state.editingMission = null;
        }

        // 提交编辑
        const handleEditSubmit = async (updatedMission) => {
            try {
                const updateData = {
                    title: updatedMission.title,
                    description: updatedMission.content || updatedMission.description,
                    price: parseFloat(updatedMission.amount || updatedMission.price),
                    location: updatedMission.location,
                    deadline: updatedMission.deadline,
                    publisherContact: updatedMission.contact || updatedMission.publisherContact,
                    publisherContactType: updatedMission.contactType || updatedMission.publisherContactType,
                    status: updatedMission.status || 'ACTIVE'
                };

                if (!updateData.price || isNaN(updateData.price)) {
                    ElMessage.warning('请输入有效的价格');
                    return;
                }

                const response = await request({
                    url: `/missions/${updatedMission.id}`,
                    method: 'put',
                    data: updateData
                });

                if (response.data) {
                    closePostMission();
                    eventBus.emit('mission-updated');  // 触发更新事件
                    emit('submit', response.data);
                } else {
                    throw new Error('修改失败');
                }
            } catch (error) {
                console.error('修改失败:', error);
                ElMessage.error(error.response?.data?.message || '修改失败');
            }
        }

        // 辅助函数
        const formatDate = (date) => {
            if (!date) return '无';
            return dayjs(date).format('MM-DD HH:mm');
        }

        const getStatusText = (status) => {
            const statusMap = {
                'ACTIVE': '进行中',
                'HIDDEN': '已隐藏',
                'ACCEPTED': '已接单',
                'IN_PROGRESS': '执行中',
                'TIMEOUT': '已超时',
                'COMPLETED': '已完成'
            }
            return statusMap[status] || status;
        }

        const getStatusType = (status) => {
            const typeMap = {
                'ACTIVE': 'primary',
                'HIDDEN': 'info',
                'ACCEPTED': 'warning',
                'IN_PROGRESS': 'warning',
                'TIMEOUT': 'danger',
                'COMPLETED': 'success'
            };
            return typeMap[status] || 'info';
        }

        const getContactTypeText = (type) => {
            const typeMap = {
                'EMAIL': '邮箱',
                'PHONE': '电话',
                'WECHAT': '微信',
                'QQ': 'QQ'
            };
            return typeMap[type] || type;
        }

        // 生命周期钩子
        onMounted(() => {
            fetchMissions();
            // 监听发布悬赏事件
            eventBus.on('mission-posted', async () => {
                await fetchMissions();
            });
            // 监听接受悬赏事件
            eventBus.on('mission-accepted', async () => {
                await fetchMissions();
            });
            // 监听更新悬赏事件
            eventBus.on('mission-updated', async () => {
                await fetchMissions();
            });
            // 监听删除悬赏事件
            eventBus.on('mission-deleted', async () => {
                await fetchMissions();
            });
            // 监听悬赏可见性变更事件
            eventBus.on('mission-visibility-changed', async () => {
                await fetchMissions();
            });
        })

        onUnmounted(() => {
            eventBus.off('mission-posted');
            eventBus.off('mission-accepted');
            eventBus.off('mission-updated');
            eventBus.off('mission-deleted');
            eventBus.off('mission-visibility-changed');
        })

        return {
            ...toRefs(state),
            handleTabChange,
            handleCurrentChange,
            handleComplete,
            handleDelete,
            confirmDelete,
            handleToggleVisibility,
            handleCancel,
            handleEdit,
            closePostMission,
            handleEditSubmit,
            formatDate,
            getStatusText,
            getStatusType,
            getContactTypeText
        }
    }
})
</script>

<style scoped>
.my-missions-dialog {
    position: fixed;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 2000;
}

.mission-container {
    background: white;
    border-radius: 16px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
    width: 90%;
    max-width: 700px;
    overflow-y: auto;
    position: relative;
    z-index: 2001;
    display: flex;
    flex-direction: column;
}

.fixed-height {
    height: 80vh;
    /* 固定高度 */
}

.mission-list-container {
    position: relative;
    min-height: 200px;  /* 减小最小高度 */
    padding: 10px 20px; /* 减小上下内边距 */
    overflow-y: auto;
    height: calc(100vh - 280px); /* 减小容器高度 */
}

.mission-list {
    margin-top: 10px; /* 减小顶部外边距 */
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 24px;
    border-bottom: 1px solid #f0f0f0;
    position: sticky;
    top: 0;
    background: white;
    z-index: 10;
    border-radius: 16px 16px 0 0;
}

.title {
    font-size: 18px;
    font-weight: 600;
    margin: 0;
    color: #333;
}

.close-icon {
    font-size: 20px;
    color: #909399;
    cursor: pointer;
    transition: all 0.3s;
}

.close-icon:hover {
    color: #108910;
    transform: rotate(90deg);
}

.main-tabs {
    margin-bottom: 16px;
    border-bottom: 1px solid rgba(16, 137, 16, 0.1);
}

.mission-tabs {
    padding: 0 16px;
}

.mission-card {
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
    padding: 12px;
    margin-bottom: 12px;
    transition: all 0.3s;
    border: 1px solid rgba(16, 137, 16, 0.1);
}

.mission-card:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
    border-color: rgba(16, 137, 16, 0.2);
}

.mission-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 12px;
}

.mission-title-wrapper {
    display: flex;
    align-items: center;
    gap: 8px;
    flex: 1;
}

.mission-title {
    font-size: 16px;
    font-weight: 600;
    margin: 0;
    color: #333;
}

.status-tag {
    white-space: nowrap;
}

.mission-actions {
    display: flex;
    gap: 4px;
}

.action-btn {
    padding: 4px;
}

.mission-info {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
}

.info-item {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.label {
    font-size: 12px;
    color: #909399;
}

.value {
    font-size: 14px;
    color: #333;
    font-weight: 500;
}

.price .value {
    color: #f56c6c;
    font-weight: 600;
    font-size: 16px;
}

.accepter-info {
    background: rgba(16, 137, 16, 0.03);
    border-radius: 8px;
    padding: 12px;
}

.accepter-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
}

.section-title {
    font-size: 13px;
    font-weight: 600;
    color: #606266;
}

.accept-time {
    font-size: 12px;
    color: #909399;
}

.accepter-content {
    display: flex;
    align-items: center;
    gap: 12px;
}

.accepter-details {
    flex: 1;
}

.contact-row {
    display: flex;
    align-items: center;
    gap: 8px;
}

.contact {
    font-size: 14px;
    color: #333;
}

.pagination-container {
    padding: 16px;
    display: flex;
    justify-content: center;
    border-top: 1px solid #f0f0f0;
    background: white;
    position: sticky;
    bottom: 0;
    z-index: 10;
}

.empty-state {
    padding: 32px 0;
    display: flex;
    justify-content: center;
    align-items: center;
    height: 100%;
}

.delete-dialog-overlay {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 2002;
}

.delete-dialog {
    background: white;
    border-radius: 8px;
    width: 360px;
    padding: 24px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.delete-dialog-content {
    text-align: center;
}

.delete-icon {
    font-size: 24px;
    color: #ff4d4f;
    margin-bottom: 16px;
}

.delete-title {
    font-size: 18px;
    font-weight: 500;
    margin-bottom: 12px;
    color: #333;
}

.delete-message {
    font-size: 14px;
    color: #666;
    line-height: 1.6;
    margin-bottom: 24px;
}

.delete-actions {
    display: flex;
    justify-content: center;
    gap: 12px;
}

.cancel-btn, .confirm-btn {
    padding: 8px 20px;
    border-radius: 4px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.3s;
}

.cancel-btn {
    background: #f5f5f5;
    border: 1px solid #d9d9d9;
    color: #666;
}

.cancel-btn:hover {
    background: #e8e8e8;
}

.confirm-btn {
    background: #ff4d4f;
    border: 1px solid #ff4d4f;
    color: white;
}

.confirm-btn:hover {
    background: #ff7875;
    border-color: #ff7875;
}

.mission-description {
    padding: 12px 16px;
    margin: 8px 0;
    background-color: rgba(16, 137, 16, 0.03);
    border-radius: 8px;
    font-size: 14px;
    color: #606266;
    line-height: 1.6;
    border: 1px solid rgba(16, 137, 16, 0.08);
    text-align: left;
    white-space: pre-wrap;
    word-break: break-word;
}

.publisher-info {
    border-radius: 8px;
    margin-bottom: 0;
}

/* 自定义按钮样式 */
.custom-button {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 16px;
    font-size: 14px;
    font-weight: 500;
    border: none;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
}

.custom-button.complete {
    color: white;
    background: linear-gradient(135deg, #108910 0%, #1aaa1a 100%);
    box-shadow: 0 2px 8px rgba(16, 137, 16, 0.2);
}

.custom-button.complete:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(16, 137, 16, 0.3);
    background: linear-gradient(135deg, #1aaa1a 0%, #108910 100%);
}

.custom-button.cancel {
    color: #f56c6c;
    background: white;
    border: 1px solid #f56c6c;
    box-shadow: 0 2px 8px rgba(245, 108, 108, 0.1);
}

.custom-button.cancel:hover {
    color: white;
    background: linear-gradient(135deg, #f56c6c 0%, #ec4141 100%);
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(245, 108, 108, 0.2);
}

.custom-button:active {
    transform: translateY(1px);
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.mission-action-buttons {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin: 8px 0 0 0;
    padding-top: 8px;
    border-top: 1px dashed rgba(16, 137, 16, 0.1);
}

/* 确保加载动画居中显示 */
:deep(.el-loading-mask) {
    display: flex;
    align-items: center;
    justify-content: center;
}
</style>
