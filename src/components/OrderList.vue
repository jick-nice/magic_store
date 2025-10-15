<template>
    <div class="order-list">
        <div v-for="order in orders" :key="order.id" class="show_part">
            <div class="show_part_title">
                <el-row justify="space-between" align="middle">
                    <el-text tag="b" style="font-size: 14px;color:rgb(51,52,55)">订单号：{{ order.orderNumber }}</el-text>
                    <el-tag :type="getStatusType(order.status)" size="small">{{ getStatusText(order) }}</el-tag>
                </el-row>
            </div>
            <div class="order-content">
                <el-image :src="order.productImage" class="product-image" fit="cover" />
                <div class="order-details">
                    <h3>{{ order.productName }}</h3>
                    <p class="price">￥{{ order.price.toFixed(2) }}</p>
                    <p class="order-time">下单时间：{{ formatTime(order.createTime) }}</p>
                </div>
                <div class="order-actions">
                    <!-- 商品订单（校园商品和闲置商品）买家操作 -->
                    <template v-if="['campus', 'secondhand'].includes(type) && role === 'buyer'">
                        <el-button v-if="order.status === 'pending'" type="danger" size="small" @click="cancelOrder(order)">取消订单</el-button>
                        <el-button v-if="order.status === 'shipped'" type="primary" size="small" @click="confirmReceived(order)">确认收货</el-button>
                        <el-button v-if="order.status === 'completed'" type="info" size="small">已完成</el-button>
                    </template>

                    <!-- 商品订单（校园商品和闲置商品）卖家操作 -->
                    <template v-if="['campus', 'secondhand'].includes(type) && role === 'seller'">
                        <el-button v-if="order.status === 'pending'" type="primary" size="small" @click="shipOrder(order)">发货</el-button>
                        <el-button v-if="order.status === 'shipped'" type="info" size="small">等待买家收货</el-button>
                        <el-button v-if="order.status === 'completed'" type="info" size="small">交易完成</el-button>
                    </template>

                    <!-- 悬赏任务买家（发布者）操作 -->
                    <template v-if="type === 'reward' && role === 'buyer'">
                        <el-button v-if="order.status === 'pending'" type="danger" size="small" @click="cancelOrder(order)">取消任务</el-button>
                        <el-button v-if="order.status === 'accepted'" type="info" size="small">等待完成</el-button>
                        <el-button v-if="order.status === 'submitted'" type="primary" size="small" @click="confirmTask(order)">确认完成</el-button>
                        <el-button v-if="order.status === 'completed'" type="info" size="small">已完成</el-button>
                    </template>

                    <!-- 悬赏任务接单者操作 -->
                    <template v-if="type === 'reward' && role === 'publisher'">
                        <el-button v-if="order.status === 'pending'" type="primary" size="small" @click="acceptTask(order)">接受任务</el-button>
                        <el-button v-if="order.status === 'accepted'" type="primary" size="small" @click="submitTaskProof(order)">提交完成凭证</el-button>
                        <el-button v-if="order.status === 'submitted'" type="info" size="small">等待确认</el-button>
                        <el-button v-if="order.status === 'completed'" type="info" size="small">任务完成</el-button>
                    </template>
                </div>
            </div>
        </div>

        <!-- 提交任务完成凭证的对话框 -->
        <el-dialog v-model="showProofDialog" title="提交完成凭证" width="30%" center>
            <el-upload
                class="upload-demo"
                action="/api/upload"
                :on-success="handleProofUploadSuccess"
                :on-error="handleProofUploadError"
                accept="image/*"
                :auto-upload="true"
            >
                <template #trigger>
                    <el-button type="primary">选择图片</el-button>
                </template>
                <template #tip>
                    <div class="el-upload__tip">
                        请上传任务完成的相关证明图片
                    </div>
                </template>
            </el-upload>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="showProofDialog = false">取消</el-button>
                    <el-button type="primary" @click="submitProof" :disabled="!proofUrl">
                        提交
                    </el-button>
                </span>
            </template>
        </el-dialog>
    </div>
</template>

<script>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

export default {
    name: 'OrderList',
    props: {
        orders: {
            type: Array,
            required: true
        },
        type: {
            type: String,
            required: true,
            validator: value => ['campus', 'secondhand', 'reward'].includes(value)
        },
        role: {
            type: String,
            required: true,
            validator: value => ['buyer', 'seller', 'publisher'].includes(value)
        }
    },
    setup(props, { emit }) {
        const showProofDialog = ref(false)
        const proofUrl = ref('')
        const currentOrder = ref(null)

        // 格式化时间
        const formatTime = (timestamp) => {
            const date = new Date(timestamp)
            return date.toLocaleString()
        }

        // 获取状态文本
        const getStatusText = (order) => {
            const statusMap = {
                // 商品订单状态
                pending: '待发货',
                shipped: '已发货',
                completed: '已完成',
                cancelled: '已取消',
                // 悬赏任务状态
                accepted: '已接单',
                submitted: '待确认',
            }
            return statusMap[order.status] || order.status
        }

        // 获取状态类型
        const getStatusType = (status) => {
            const typeMap = {
                pending: 'warning',
                shipped: 'primary',
                completed: 'success',
                cancelled: 'info',
                accepted: 'primary',
                submitted: 'warning'
            }
            return typeMap[status] || 'info'
        }

        // 取消订单
        const cancelOrder = async (order) => {
            try {
                emit('update-status', order.id, 'cancelled')
                ElMessage.success('订单已取消')
            } catch (error) {
                ElMessage.error('取消订单失败')
            }
        }

        // 确认收货
        const confirmReceived = async (order) => {
            try {
                emit('update-status', order.id, 'completed')
                ElMessage.success('已确认收货')
            } catch (error) {
                ElMessage.error('确认收货失败')
            }
        }

        // 发货
        const shipOrder = async (order) => {
            try {
                emit('update-status', order.id, 'shipped')
                ElMessage.success('已发货')
            } catch (error) {
                ElMessage.error('发货失败')
            }
        }

        // 接受任务
        const acceptTask = async (order) => {
            try {
                emit('update-status', order.id, 'accepted')
                ElMessage.success('已接受任务')
            } catch (error) {
                ElMessage.error('接受任务失败')
            }
        }

        // 打开提交凭证对话框
        const submitTaskProof = (order) => {
            currentOrder.value = order
            showProofDialog.value = true
        }

        // 处理凭证上传成功
        const handleProofUploadSuccess = async (response) => {
            try {
     
                proofUrl.value = response.url
                ElMessage.success('上传成功')
            } catch (error) {
                ElMessage.error('上传凭证失败')
            }
        }

        // 处理凭证上传失败
        const handleProofUploadError = () => {
            ElMessage.error('上传失败')
        }

        // 提交凭证
        const submitProof = async () => {
            if (!proofUrl.value) {
                ElMessage.warning('请先上传完成凭证')
                return
            }

            try {
                emit('update-status', currentOrder.value.id, 'submitted', proofUrl.value)
                showProofDialog.value = false
                proofUrl.value = ''
                currentOrder.value = null
                ElMessage.success('提交成功')
            } catch (error) {
                ElMessage.error('提交失败')
            }
        }

        // 确认任务完成
        const confirmTask = async (order) => {
            try {
                emit('update-status', order.id, 'completed')
                ElMessage.success('已确认任务完成')
            } catch (error) {
                ElMessage.error('确认失败')
            }
        }

        return {
            showProofDialog,
            proofUrl,
            formatTime,
            getStatusText,
            getStatusType,
            cancelOrder,
            confirmReceived,
            shipOrder,
            acceptTask,
            submitTaskProof,
            handleProofUploadSuccess,
            handleProofUploadError,
            submitProof,
            confirmTask
        }
    }
}
</script>

<style scoped>
.order-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.show_part {
    background-color: #fff;
    border-radius: 4px;
    box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}

.show_part_title {
    padding: 16px;
    border-bottom: 1px solid #f0f0f0;
}

.order-content {
    padding: 16px;
    display: flex;
    gap: 20px;
    align-items: center;
}

.product-image {
    width: 100px;
    height: 100px;
    border-radius: 4px;
}

.order-details {
    flex: 1;
}

.order-details h3 {
    margin: 0 0 10px 0;
    font-size: 16px;
    color: #303133;
}

.price {
    color: rgb(245, 108, 108);
    font-size: 18px;
    font-weight: bold;
    margin: 5px 0;
}

.order-time {
    color: #909399;
    font-size: 12px;
    margin: 5px 0;
}

.order-actions {
    display: flex;
    gap: 8px;
    align-items: center;
}

.upload-demo {
    text-align: center;
}

.el-upload__tip {
    color: #909399;
    font-size: 12px;
    margin-top: 5px;
}

:deep(.el-button--primary) {
    --el-button-bg-color: rgb(16, 137, 16);
    --el-button-border-color: rgb(16, 137, 16);
    --el-button-hover-bg-color: rgb(21, 157, 21);
    --el-button-hover-border-color: rgb(21, 157, 21);
}

:deep(.el-button--primary.is-plain) {
    --el-button-bg-color: transparent;
    --el-button-border-color: rgb(16, 137, 16);
    --el-button-hover-bg-color: rgb(16, 137, 16);
    --el-button-hover-border-color: rgb(16, 137, 16);
    --el-button-text-color: rgb(16, 137, 16);
}

:deep(.el-dialog__header) {
    text-align: center;
}
</style>
