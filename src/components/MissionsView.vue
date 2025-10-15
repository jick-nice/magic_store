<template>
  <div class="mission-container">
    <!-- Loading 状态 -->
    <el-skeleton v-if="loading" :rows="3" animated>
      <template #template>
        <div class="mission-list">
          <div v-for="i in 9" :key="i" class="mission-card">
            <!-- 图片区域骨架 -->
            <div class="image-container">
              <el-skeleton-item variant="image" style="width: 100%; height: 140px" />
            </div>
            <!-- 内容区域骨架 -->
            <div class="content">
              <!-- 时间和地点骨架 -->
              <div class="info-row">
                <el-skeleton-item variant="text" style="width: 45%" />
                <el-skeleton-item variant="text" style="width: 45%" />
              </div>
              <!-- 描述骨架 -->
              <div style="margin: 12px 0">
                <el-skeleton-item variant="text" style="width: 100%" />
                <el-skeleton-item variant="text" style="width: 80%" />
              </div>
              <!-- 底部信息骨架 -->
              <div class="footer">
                <el-skeleton-item variant="text" style="width: 40%" />
                <el-skeleton-item variant="button" style="width: 80px; height: 28px" />
              </div>
            </div>
          </div>
        </div>
      </template>
    </el-skeleton>

    <!-- 空数据状态 -->
    <el-empty v-else-if="!missions.length" description="暂无数据" class="empty-state">
    </el-empty>

    <!-- 正常数据显示 -->
    <div v-else class="mission-list">
      <div v-for="mission in missions" :key="mission.id" class="mission-card">
        <!-- 图片背景区域 -->
        <div class="image-container">
          <el-image :src="mission.images && mission.images.length > 0 ? mission.images[0] : '/default-mission.jpg'"
            fit="cover" class="background-image" />
          <div class="image-overlay">
            <h3 class="mission-title">{{ mission.title }}</h3>
            <div class="price-tag">
              <span class="currency">¥</span>
              <span class="amount">{{ mission.price }}</span>
            </div>
          </div>
        </div>

        <!-- 内容区域 -->
        <div class="content">
          <!-- 截止时间和地点 -->
          <div class="info-row">
            <div class="info-item">
              <el-icon>
                <Timer />
              </el-icon>
              <span>截止 {{ formatDate(mission.deadline) }}</span>
            </div>
            <div class="info-item">
              <el-icon>
                <Location />
              </el-icon>
              <span>{{ mission.location }}</span>
            </div>
          </div>

          <!-- 任务描述 -->
          <el-tooltip class="description-tooltip" effect="dark" :content="mission.description" placement="top"
            :show-after="200">
            <div class="description">{{ mission.description }}</div>
          </el-tooltip>

          <!-- 发布者信息和操作按钮 -->
          <div class="footer">
            <div class="publisher">
              <el-avatar :size="28"
                :src="mission.publisherAvatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" />
              <span class="contact">{{ mission.publisherContact }}</span>
            </div>
            <el-button :type="getButtonType(mission.status, mission)" class="action-button"
              :disabled="mission.status !== 'ACTIVE' || isOwnMission(mission)" @click="handleAcceptMission(mission)">
              {{ getButtonText(mission.status, isOwnMission(mission)) }}
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页器 -->
    <div class="pagination-container" v-if="total > pageSize">
      <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" :total="total"
        layout="prev, pager, next" @current-change="handleCurrentChange" background class="pagination" />
    </div>
  </div>
</template>

<script>
import dayjs from 'dayjs'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { reactive, toRefs } from 'vue'
import { getCurrentInstance, onMounted, onUnmounted } from 'vue'

export default {
  name: 'MissionsView',

  setup() {
    const { proxy } = getCurrentInstance()
    const eventBus = proxy.$eventBus

    const state = reactive({
      missions: [],
      loading: false,
      currentPage: 1,
      pageSize: 9,
      total: 0,
      userInfo: {
        username: '',
        email: '',
        avatar: ''
      }
    })

    const fetchMissions = async () => {
      try {
        state.loading = true
        const response = await request({
          url: '/missions',
          method: 'get',
          params: {
            page: state.currentPage - 1,
            size: state.pageSize
          }
        })

        // 修改数据处理逻辑
        if (response) {
          // 如果响应数据直接包含content
          if (response.content && Array.isArray(response.content)) {
            state.missions = response.content
            state.total = response.totalElements || 0
          }
          // 如果响应数据在data对象中
          else if (response.data?.content && Array.isArray(response.data.content)) {
            state.missions = response.data.content
            state.total = response.data.totalElements || 0
          }
          // 如果响应直接是数组
          else if (Array.isArray(response)) {
            state.missions = response
            state.total = response.length
          }
          // 如果响应的data是数组
          else if (Array.isArray(response.data)) {
            state.missions = response.data
            state.total = response.data.length
          }
          else {
            state.missions = []
            state.total = 0
          }
        }
      } catch (error) {
        ElMessage.error('获取悬赏列表失败')
        console.error('获取悬赏列表失败:', error)
      } finally {
        state.loading = false
      }
    }


    const handleSizeChange = (val) => {
      state.pageSize = val
      state.currentPage = 1
      fetchMissions()
    }

    const handleCurrentChange = (val) => {
      state.currentPage = val
      fetchMissions()
    }

    const isOwnMission = (mission) => {
      return state.userInfo.email && mission.publisherEmail === state.userInfo.email
    }

    const handleAcceptMission = async (mission) => {
      const token = localStorage.getItem('token')
      if (!token) {
        ElMessage.warning('请先登录')
        return
      }

      if (isOwnMission(mission)) {
        ElMessage.warning('不能接取自己发布的任务')
        return
      }

      if (mission.status !== 'ACTIVE') {
        ElMessage.warning('该任务已不可接取')
        return
      }

      try {
        const response = await request({
          url: `/missions/${mission.id}/accept`,
          method: 'post'
        })

        if (response.data) {
          ElMessage.success('接单成功')
          await fetchMissions()
        }
      } catch (error) {
        if (error.response?.status === 401) {
          ElMessage.error('请先登录')
        } else if (error.response?.data?.message) {
          ElMessage.error(error.response.data.message)
        }
        console.error('接单失败:', error)
      }
    }

    // 修改按钮文本显示
    const getButtonText = (status, isOwn) => {
      if (isOwn) {
        return '不可接单'
      }
      return {
        'ACTIVE': '立即接单',
        'ACCEPTED': '已被接单',  // 修改文本
        'IN_PROGRESS': '进行中',
        'COMPLETED': '已完成',
        'TIMEOUT': '已超时'
      }[status] || '不可操作'
    }

    // 修改按钮状态判断
    const getButtonType = (status, mission) => {
      if (isOwnMission(mission) || status !== 'ACTIVE') {
        return 'info'
      }
      return 'primary'
    }

    // 在组件挂载时添加事件监听
    onMounted(() => {
      fetchMissions()  // 初始获取任务列表

      // 监听所有可能需要刷新列表的事件
      const events = [
        'mission-posted',
        'mission-updated',
        'mission-deleted',
        'mission-visibility-changed',
        'mission-accepted',
        'refreshMissions'
      ]

      // 统一添加事件监听
      events.forEach(event => {
        eventBus.on(event, async () => {
          console.log(`Refreshing missions list due to ${event} event`)
          try {
            await fetchMissions()
            console.log('Missions list refreshed successfully')
          } catch (error) {
            console.error('Failed to refresh missions list:', error)
          }
        })
      })
    })

    // 在组件卸载时移除事件监听
    onUnmounted(() => {
      const events = [
        'mission-posted',
        'mission-updated',
        'mission-deleted',
        'mission-visibility-changed',
        'mission-accepted',
        'refreshMissions'
      ]

      // 统一移除事件监听
      events.forEach(event => {
        eventBus.off(event, fetchMissions)
      })
    })

    return {
      ...toRefs(state),
      fetchMissions,
      handleSizeChange,
      handleCurrentChange,
      formatDate(date) {
        return dayjs(date).format('YYYY-MM-DD HH:mm')
      },
      getStatusType(status) {
        const map = {
          'ACTIVE': 'success',
          'HIDDEN': 'info',
          'ACCEPTED': 'warning',
          'IN_PROGRESS': 'primary',
          'TIMEOUT': 'danger',
          'COMPLETED': 'success'
        }
        return map[status] || 'info'
      },
      getStatusText(status) {
        const statusMap = {
          'ACTIVE': '进行中',
          'HIDDEN': '已隐藏',
          'ACCEPTED': '已接单',
          'IN_PROGRESS': '执行中',
          'TIMEOUT': '已超时',
          'COMPLETED': '已完成'
        }
        return statusMap[status]
      },
      getButtonText,
      getButtonType,
      truncateDescription(desc) {
        return desc.length > 100 ? desc.substr(0, 100) + '...' : desc
      },
      formatTimeLimit(minutes) {
        if (minutes < 60) {
          return `${minutes}分钟`
        } else {
          const hours = Math.floor(minutes / 60)
          const remainingMinutes = minutes % 60
          return remainingMinutes > 0
            ? `${hours}小时${remainingMinutes}分钟`
            : `${hours}小时`
        }
      },
      getTimeUrgencyClass(mission) {
        if (mission.timeLimit) {
          return mission.timeLimit <= 60 ? 'urgent'
            : mission.timeLimit <= 180 ? 'normal'
              : 'relaxed'
        } else {
          const deadline = dayjs(mission.deadline)
          const now = dayjs()
          const hoursLeft = deadline.diff(now, 'hour')
          return hoursLeft <= 12 ? 'urgent'
            : hoursLeft <= 48 ? 'normal'
              : 'relaxed'
        }
      },
      getTimeClass(mission) {
        if (!mission.deadline) return 'relaxed'
        const now = dayjs()
        const deadline = dayjs(mission.deadline)
        const hoursLeft = deadline.diff(now, 'hour')

        if (hoursLeft <= 24) return 'urgent'
        if (hoursLeft <= 72) return 'normal'
        return 'relaxed'
      },
      handleMissionClick(mission) {
        console.log('Clicked mission:', mission)
      },
      isOwnMission,
      handleAcceptMission,
      getStatusClass(status) {
        const classes = []
        if (status === 'ACCEPTED') classes.push('accepted')
        if (status === 'IN_PROGRESS') classes.push('in-progress')
        return classes.join(' ')
      }
    }
  },
}
</script>

<style scoped>
.mission-container {
  padding: 24px;
  background-color: #f9fafb;
  position: relative;
  min-height: calc(100vh - 60px);
  /* 减去头部高度 */
  padding-bottom: 80px;
  /* 增加底部间距 */
}

.mission-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px;
  padding: 16px;
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.mission-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
  width: 260px;
  height: 300px;
  flex: 0 0 auto;
}

.mission-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.image-container {
  position: relative;
  width: 100%;
  height: 140px;
  background: #f5f5f5;
}

.background-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: brightness(0.9) blur(1px);
  /* 轻微模糊和降低亮度 */
}

.image-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to bottom,
      rgba(0, 0, 0, 0.2),
      rgba(0, 0, 0, 0.4));
  /* 渐变背景增加文字可读性 */
  padding: 12px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.mission-title {
  color: white;
  font-size: 24px;
  font-weight: 500;
  font-family: 'A';
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  border-radius: 24px;
  background: rgba(0, 0, 0, 0.7);
  /* 添加文字阴影 */
}

.price-tag {
  border-radius: 20px;
  padding: 0 18px;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  width: fit-content;
  background: rgba(0, 0, 0, 0.7);
}

.currency {
  color: #67c23a;
  font-size: 14px;
  font-weight: 500;
  opacity: 0.9;
}

.amount {
  color: #67c23a;
  font-size: 20px;
  font-weight: 600;
  font-family: 'A';
  letter-spacing: -0.5px;
}

/* 添加图片容器的hover效果 */
.image-container:hover .background-image {
  filter: brightness(1) blur(0);
  transition: filter 0.3s ease;
}

.image-container:hover .image-overlay {
  background: linear-gradient(to bottom,
      rgba(0, 0, 0, 0.3),
      rgba(0, 0, 0, 0.5));
}

.content {
  padding: 12px;
}

.info-row {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  margin-bottom: 8px;

}

.info-item {
  display: flex;
  align-items: center;
  gap: 2px;
  color: #909399;
  font-size: 12px;
  font-family: 'A';
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.description {
  margin: 8px 0;
  color: #666;
  font-size: 14px;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  font-family: 'A';
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  font-weight: bold;
  text-align: left;
}

.description-tooltip {
  width: 100%;
}

:deep(.el-tooltip__trigger) {
  width: 100%;
}

/* 自定义 tooltip 样式 */
:deep(.el-popper.is-dark) {
  max-width: 300px;
  font-size: 13px;
  line-height: 1.5;
  font-family: 'A';
}

.footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 8px;
  border-top: 1px solid #f0f0f0;
}

.publisher {
  display: flex;
  align-items: center;
  gap: 6px;
}

.contact {
  color: #909399;
  font-size: 12px;
  font-family: 'A';
}

.action-button {
  min-width: 80px;
  height: 28px;
  border-radius: 4px;
  font-size: 12px;
  font-family: 'A';
  padding: 0 12px;
  transition: all 0.3s ease;
}

.action-button:not(:disabled) {
  background-color: #2c2c2c;
  /* 改为深色，与左侧菜单一致 */
  border-color: #2c2c2c;
  color: white;
}

.action-button:not(:disabled):hover {
  background-color: #3c3c3c;
  border-color: #3c3c3c;
  opacity: 0.95;
}

.action-button:disabled {
  background-color: #f5f7fa;
  border-color: #e4e7ed;
  color: #c0c4cc;
}

/* 添加一个小图标在价格前面 */
.price-container {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #108910;
}

.price-icon {
  font-size: 14px;
}

/* 状态标签样式 */
.status-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-tag.success {
  background-color: rgba(103, 194, 58, 0.1);
  color: #67C23A;
}

.status-tag.warning {
  background-color: rgba(230, 162, 60, 0.1);
  color: #E6A23C;
}

.loading-state {
  padding: 20px;
}

.skeleton-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(16, 137, 16, 0.08);
}

.empty-text {
  color: #909399;
  font-size: 14px;
  margin-top: 8px;
}

/* 骨架屏样式优化 */
:deep(.el-skeleton__item) {
  background: linear-gradient(90deg,
      rgba(190, 190, 190, 0.2) 25%,
      rgba(129, 129, 129, 0.24) 37%,
      rgba(190, 190, 190, 0.2) 63%);
  background-size: 400% 100%;
  animation: skeleton-loading 1.4s ease infinite;
  border-radius: 4px;
}

@keyframes skeleton-loading {
  0% {
    background-position: 100% 50%;
  }

  100% {
    background-position: 0 50%;
  }
}

/* Empty 状态样式优化 */
.empty-state {
  padding: 32px 0;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

:deep(.el-empty) {
  padding: 40px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.06);
  margin: 20px 0;
}

:deep(.el-empty__description) {
  margin-top: 20px;
  font-size: 16px;
  color: #666;
}

:deep(.el-empty__image) {
  display: flex;
  justify-content: center;
  align-items: center;
  background: rgba(16, 137, 16, 0.05);
  border-radius: 50%;
  padding: 20px;
}

.pagination-container {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  width: 100%;
  display: flex;
  justify-content: center;
  padding: 20px 0;
  background-color: #f9fafb;
}

.pagination {
  margin: 8px 0;
}

/* 修改分页器的样式 */
:deep(.el-pagination.is-background .el-pager li:not(.is-disabled).is-active) {
  background-color: #108910;
}

:deep(.el-pagination.is-background .el-pager li:not(.is-disabled):hover) {
  color: #108910;
}

.mission-title:hover,
.mission-price:hover,
.time-info:hover {
  transform: translateY(-2px);
  transition: transform 0.3s ease;
}

.mission-title,
.mission-price,
.time-info {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.el-carousel {
  border-radius: 16px 16px 0 0;
  overflow: hidden;
}

.el-carousel__indicators {
  transform: translateY(10px);
}

.el-carousel__indicator--button {
  opacity: 0.8;
  background-color: rgba(255, 255, 255, 0.7);
  border-radius: 50%;
  width: 8px;
  height: 8px;
}

.el-carousel__indicator.is-active .el-carousel__button {
  background-color: #108910;
}

.el-carousel__arrow {
  background-color: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  width: 36px;
  height: 36px;
  font-size: 20px;
  transition: all 0.3s ease;
}

.el-carousel__arrow:hover {
  background-color: rgba(16, 137, 16, 0.8);
  transform: scale(1.1);
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(16, 137, 16, 0.7);
  }

  70% {
    box-shadow: 0 0 0 10px rgba(16, 137, 16, 0);
  }

  100% {
    box-shadow: 0 0 0 0 rgba(16, 137, 16, 0);
  }
}

.time-info.urgent {
  animation: pulse 2s infinite;
}

/* 添加自己发布的任务按钮样式 */
.action-button:disabled {
  background-color: #f0f0f0 !important;
  border-color: #dcdfe6 !important;
  color: #909399 !important;
  cursor: not-allowed;
  box-shadow: none !important;
}
</style>