<template>
    <div class="order-view">
        <el-container>
            <el-header style="padding: 0;">
                <HeaderView />
            </el-header>
            <el-container>
                <el-aside width="36vh" class="aside-scrollable">
                    <Menu />
                </el-aside>
                <el-main class="main-scrollable">
                    <div class="top-container">
                        <div class="filter-container">
                            <LineView dir="row" jus="" ali="center" gap="" height="" width="" margin="" padding="">
                                <TextView size="" color="" weight="" family="A" margin="" padding="" title="">商品分类：
                                </TextView>
                                <div class="button-group">
                                    <button :class="['filter-button', activeCategory === 'campus' ? 'active' : '']"
                                        @click="activeCategory = 'campus'">
                                        校园商品
                                    </button>
                                    <button :class="['filter-button', activeCategory === 'secondhand' ? 'active' : '']"
                                        @click="activeCategory = 'secondhand'">
                                        闲置商品
                                    </button>
                                </div>
                            </LineView>
                        </div>
                    </div>

                    <!-- 订单列表 -->
                    <div class="order-list">
                        <!-- 订单统计 -->
                        <div class="order-summary">
                            <div class="summary-item">
                                <span class="summary-number">{{ orders.length }}</span>
                                <span class="summary-label">全部订单</span>
                            </div>
                            <div class="summary-item">
                                <span class="summary-number">{{ getPendingCount }}</span>
                                <span class="summary-label">待付款</span>
                            </div>
                            <div class="summary-item">
                                <span class="summary-number">{{ getShippedCount }}</span>
                                <span class="summary-label">已发货</span>
                            </div>
                            <div class="summary-item">
                                <span class="summary-number">{{ getCompletedCount }}</span>
                                <span class="summary-label">已完成</span>
                            </div>
                        </div>

                        <!-- 加载状态 -->
                        <div v-if="state.loading" class="loading-container">
                            <el-skeleton :rows="3" animated>
                                <template #template>
                                    <div v-for="i in 3" :key="i" class="order-card skeleton-card">
                                        <div class="order-header">
                                            <el-skeleton-item variant="text" style="width: 30%" />
                                            <el-skeleton-item variant="text" style="width: 20%" />
                                        </div>
                                        <div class="order-items">
                                            <div v-for="j in 2" :key="j" class="order-item">
                                                <el-skeleton-item variant="image" style="width: 60px; height: 60px" />
                                                <div class="item-info" style="flex: 1">
                                                    <el-skeleton-item variant="text" style="width: 50%" />
                                                    <el-skeleton-item variant="text" style="width: 30%" />
                                                </div>
                                            </div>
                                        </div>
                                        <div class="order-footer">
                                            <el-skeleton-item variant="text" style="width: 20%" />
                                            <el-skeleton-item variant="text" style="width: 30%" />
                                        </div>
                                    </div>
                                </template>
                            </el-skeleton>
                        </div>

                        <!-- 空状态 -->
                        <el-empty v-else-if="!orders.length" description="暂无订单" />

                        <!-- 订单列表 -->
                        <div v-else v-for="order in orders" :key="order.id" class="order-card">
                            <div class="order-header">
                                <div class="order-header-left">
                                    <span class="order-no">订单号：{{ order.orderNo }}</span>
                                    <span class="order-date">{{ new Date(order.createdAt).toLocaleString('zh-CN') }}</span>
                                </div>
                                <span :class="['order-status', `status-${order.status.toLowerCase()}`]">
                                    {{ statusTextMap[order.status] }}
                                </span>
                            </div>
                            
                            <div class="order-items">
                                <div v-for="item in order.orderItems" :key="item.id" class="order-item">
                                    <img :src="item.productImage" class="item-image" />
                                    <div class="item-info">
                                        <div class="item-name">{{ item.productName }}</div>
                                        <div class="item-price">
                                            <span class="price">¥{{ item.price }}</span>
                                            <span class="quantity">x{{ item.quantity }}</span>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <div class="order-footer">
                                <div class="order-actions">
                                    <button class="action-button" v-if="order.status === 'PENDING'">去支付</button>
                                    <button class="action-button" v-if="order.status === 'SHIPPED'">确认收货</button>
                                </div>
                                <div class="order-total">
                                    共{{ order.orderItems.reduce((sum, item) => sum + item.quantity, 0) }}件商品
                                    <span class="total-amount">合计：¥{{ order.totalAmount }}</span>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 分页组件 -->
                    <div class="pagination-container" v-if="state.total > 0">
                        <el-pagination
                            v-model:current-page="state.currentPage"
                            :page-size="state.pageSize"
                            :total="state.total"
                            @current-change="handlePageChange"
                            layout="prev, pager, next"
                        />
                    </div>
                </el-main>
            </el-container>
        </el-container>
    </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted, watch } from 'vue'
import HeaderView from '@/components/Header.vue'
import Menu from '@/components/Menu.vue'
import LineView from '@/components/LineView.vue'
import TextView from '@/components/TextView.vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const activeCategory = ref('campus')
const orders = ref([])

// 订单状态文本映射
const statusTextMap = {
    'PENDING': '待付款',
    'PAID': '待发货',
    'SHIPPED': '已发货',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消',
    'REFUNDED': '已退款'
}

// 计算各状态订单数量
const getPendingCount = computed(() => 
    orders.value.filter(order => order.status === 'PENDING').length
)

const getShippedCount = computed(() => 
    orders.value.filter(order => order.status === 'SHIPPED').length
)

const getCompletedCount = computed(() => 
    orders.value.filter(order => order.status === 'COMPLETED').length
)

const state = reactive({
    loading: false,
    currentPage: 1,
    pageSize: 10,
    total: 0
})

const fetchOrders = async () => {
    try {
        state.loading = true
        const response = await request({
            url: '/orders',
            method: 'get',
            params: {
                page: state.currentPage - 1,
                size: state.pageSize,
                type: activeCategory.value === 'campus' ? 'NORMAL' : 
                      activeCategory.value === 'secondhand' ? 'SECOND_HAND' : ''
            }
        })

        if (response.content) {
            orders.value = response.content
            state.total = response.totalElements
        }
    } catch (error) {
        console.error('获取订单列表失败:', error)
        ElMessage.error('获取订单列表失败')
    } finally {
        state.loading = false
    }
}

// 分页变化处理
const handlePageChange = (newPage) => {
    state.currentPage = newPage
    fetchOrders()
}

// 监听分类切换
watch(activeCategory, () => {
    state.currentPage = 1
    fetchOrders()
})

// 组件挂载时获取订单列表
onMounted(() => {
    fetchOrders()
})
</script>

<style scoped>
.order-view {
    height: 100vh;
    background-color: white;
}

.aside-scrollable {
    overflow-y: auto;
    height: calc(100vh - 60px);
    background-color: white;
    border-right: .5px solid #f0f0f0;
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

.button-group {
    display: flex;
    gap: 12px;
}

.filter-button {
    padding: 6px 16px;
    border: none;
    background: #f5f5f5;
    border-radius: 12px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    color: #666;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
    position: relative;
    overflow: hidden;
}

.filter-button:hover {
    color: rgb(16, 137, 16);
    background: #e8f5e8;
    transform: translateY(-1px);
    box-shadow: 0 4px 8px rgba(16, 137, 16, 0.1);
}

.filter-button.active {
    background: rgb(16, 137, 16);
    color: white;
    box-shadow: 0 4px 12px rgba(16, 137, 16, 0.2);
}

.filter-button.active:hover {
    transform: translateY(-1px);
    box-shadow: 0 6px 12px rgba(16, 137, 16, 0.25);
}

/* 订单列表样式 */
.order-list {
    margin-top: 20px;
    display: flex;
    flex-direction: column;
    gap: 16px;
}

.order-card {
    background: white;
    border-radius: 12px;
    padding: 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    transition: all 0.3s ease;
}

.order-card:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 12px;
    border-bottom: 1px solid #f0f0f0;
}

.order-no {
    color: #666;
    font-size: 13px;
}

.order-status {
    padding: 4px 8px;
    border-radius: 6px;
    font-size: 12px;
}

.status-pending {
    background: #fff7e6;
    color: #fa8c16;
}

.status-shipped {
    background: #e6fffb;
    color: #13c2c2;
}

.status-completed {
    background: #f6ffed;
    color: rgb(16, 137, 16);
}

.order-items {
    padding: 12px 0;
}

.order-item {
    display: flex;
    gap: 12px;
    padding: 8px 0;
}

.item-image {
    width: 60px;
    height: 60px;
    object-fit: cover;
    border-radius: 6px;
}

.item-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    padding: 5px 0;
}

.item-name {
    font-size: 14px;
    color: #333;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-align: left;
    font-weight: bold;
}

.item-price {
    display: flex;
    align-items: center;
    gap: 8px;
}

.price {
    color: #ff4d4f;
    font-size: 14px;
    font-weight: bold;
}

.quantity {
    color: #999;
    font-size: 13px;
}

.order-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 12px;
    border-top: 1px solid #f0f0f0;
}

.order-time {
    color: #999;
    font-size: 13px;
}

.order-total {
    font-size: 13px;
    color: #666;
}

.total-amount {
    margin-left: 8px;
    color: #ff4d4f;
    font-weight: 500;
}

.order-summary {
    display: flex;
    justify-content: space-around;
    padding: 16px;
    background: white;
    border-radius: 8px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
    margin-bottom: 20px;
}

.summary-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
}

.summary-number {
    font-family: A;
    font-size: 20px;
    color: rgb(16, 137, 16);
    font-weight: 600;
}

.summary-label {
    font-family: A;
    font-size: 13px;
    color: #666;
}

.order-header-left {
    display: flex;
    gap: 16px;
    align-items: center;
}

.order-date {
    color: #999;
    font-size: 13px;
}

.order-actions {
    display: flex;
    gap: 12px;
}

.action-button {
    padding: 6px 16px;
    border: none;
    background: rgb(16, 137, 16);
    color: white;
    border-radius: 6px;
    font-size: 13px;
    cursor: pointer;
    transition: all 0.3s;
    font-family: A;
}

.action-button:hover {
    opacity: 0.9;
    transform: translateY(-1px);
}

.action-button.secondary {
    background: #f5f5f5;
    color: #666;
}

.action-button.secondary:hover {
    background: #e8e8e8;
}

.item-name {
    font-family: A;
}

.price, .quantity, .total-amount {
    font-family: A;
}

/* 修改现有样式 */
.order-card {
    border: 1px solid #f0f0f0;
}

.order-status {
    font-family: A;
    font-weight: 500;
}

.order-no {
    font-family: A;
    font-weight: 500;
}

/* 添加一些动画效果 */
.order-card {
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.order-card:hover {
    border-color: rgb(16, 137, 16, 0.3);
}

.order-items {
    position: relative;
}

.order-items::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(to right, transparent, #f0f0f0, transparent);
}

/* 添加响应式设计 */
@media screen and (max-width: 768px) {
    .order-summary {
        flex-wrap: wrap;
        gap: 16px;
    }
    
    .summary-item {
        width: calc(50% - 8px);
    }
}

.pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
}

/* 添加骨架屏样式 */
.skeleton-card {
    margin-bottom: 20px;
    padding: 16px;
    background: white;
    border-radius: 8px;
}

:deep(.el-skeleton__item) {
    background: linear-gradient(90deg,
        rgba(190, 190, 190, 0.2) 25%,
        rgba(129, 129, 129, 0.24) 37%,
        rgba(190, 190, 190, 0.2) 63%);
    background-size: 400% 100%;
    animation: skeleton-loading 1.4s ease infinite;
}

@keyframes skeleton-loading {
    0% {
        background-position: 100% 50%;
    }
    100% {
        background-position: 0 50%;
    }
}

.loading-container {
    padding: 20px;
}
</style>