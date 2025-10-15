<template>
  <div class="min-h-screen w-full flex items-center justify-center bg-gradient-to-b from-green-50 to-white">
    <div class="w-[600px] text-center relative">
      <!-- 移除背景装饰图 -->
      <div class="absolute inset-0 -z-10 bg-opacity-50 bg-white rounded-3xl shadow-lg"></div>

      <!-- 成功图标区域 -->
      <div class="mb-8 relative">
        <div
          class="w-24 h-24 mx-auto bg-gradient-to-r from-green-500 to-green-400 rounded-full flex items-center justify-center">
          <el-icon class="text-white text-5xl">
            <CircleCheckFilled />
          </el-icon>
        </div>
        <div class="absolute -top-4 -right-4">
          <el-icon class="text-yellow-400 text-2xl animate-bounce">
            <StarFilled />
          </el-icon>
        </div>
      </div>

      <!-- 文字信息区域 -->
      <h1 class="text-3xl font-bold text-gray-800 mb-4">支付成功！</h1>
      <p class="text-gray-600 mb-8">感谢您的购买，我们将尽快为您发货</p>

      <!-- 订单信息卡片 -->
      <div class="bg-white p-8 rounded-2xl shadow-lg mb-8">
        <div class="grid grid-cols-2 gap-4">
          <div class="text-left">
            <p class="text-gray-500 mb-2">订单编号</p>
            <p class="font-medium">{{ orderInfo.orderId || '-' }}</p>
          </div>
          <div class="text-left">
            <p class="text-gray-500 mb-2">支付金额</p>
            <p class="font-medium text-green-600">¥ {{ orderInfo.amount || '0.00' }}</p>
          </div>
          <div class="text-left">
            <p class="text-gray-500 mb-2">支付方式</p>
            <LineView ali="center" gap="5px">
              <el-image style="width: 20px; height: 20px;" :src="require('./images/alipay.png')" />
              <p class="font-medium">支付宝</p>

            </LineView>
          </div>
          <div class="text-left">
            <p class="text-gray-500 mb-2">支付时间</p>
            <p class="font-medium">{{ orderInfo.payTime || '-' }}</p>
          </div>
        </div>
      </div>

      <!-- 按钮区域 -->
      <div class="flex justify-center gap-4">
        <!-- <el-button type="success"
          class="!rounded-full !bg-gradient-to-r !from-green-600 !to-green-500 !border-none !px-8 !h-12 !text-white hover:!shadow-lg transition-all duration-300"
          @click="viewOrderDetails">
          <el-icon class="mr-1">
            <Document />
          </el-icon>
          查看订单详情
        </el-button> -->
        <el-button plain
          class="!rounded-full !px-8 !h-12 !border-green-500 !text-green-500 hover:!bg-green-50 transition-all duration-300"
          @click="backToHome">
          <el-icon class="mr-1">
            <House />
          </el-icon>
          返回首页
        </el-button>
      </div>

      <!-- 装饰元素 -->
      <div class="absolute -bottom-4 -left-4">
        <el-icon class="text-green-400 text-xl animate-pulse">
          <StarFilled />
        </el-icon>
      </div>
      <div class="absolute top-0 right-0">
        <el-icon class="text-yellow-300 text-sm">
          <CirclePlus />
        </el-icon>
      </div>
    </div>
  </div>
</template>

<script>
import { CircleCheckFilled, StarFilled, CirclePlus, House } from '@element-plus/icons-vue'
import request from '@/utils/request'
export default {
  name: 'PaymentSuccess',
  components: {
    CircleCheckFilled,
    StarFilled,
    CirclePlus,
    // Document,
    House
  },
  data() {
    return {
      orderInfo: {
        orderId: '',
        amount: '',
        payTime: ''
      }
    }
  },
  async created() {
    try {
      const params = new URLSearchParams(window.location.search);
      const orderNo = params.get('out_trade_no');
      const tradeNo = params.get('trade_no');

      if (!orderNo || !tradeNo) {
        this.$message.error('订单参数不完整');
        return;
      }

      const response = await request.post('/pay/orders/create', {
        orderNo,
        tradeNo
      });

      if (response.code === 200 || response.code === '200') {
        this.$message.success('订单创建成功');
        this.orderInfo = {
          orderId: orderNo,
          amount: params.get('total_amount') || '0.00',
          payTime: this.formatDate(new Date())
        };
      } else {
        this.$message.error(response.msg || '订单创建失败');
      }
    } catch (error) {
      console.error('创建订单失败:', error);
      this.$message.error(error.response?.msg || '订单创建失败，请联系客服');
    }
  },
  methods: {
    formatDate(date) {
      const pad = (n) => n.toString().padStart(2, '0')
      return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
    },
    viewOrderDetails() {
      // 跳转到订单详情页
      this.$router.push(`/order/${this.orderInfo.orderId}`)
    },
    backToHome() {
      // 返回首页
      this.$router.push('/')
    }
  }
}
</script>

<style scoped>
.animate-bounce {
  animation: bounce 1s infinite;
}

.animate-pulse {
  animation: pulse 2s infinite;
}

@keyframes bounce {

  0%,
  100% {
    transform: translateY(-25%);
    animation-timing-function: cubic-bezier(0.8, 0, 1, 1);
  }

  50% {
    transform: translateY(0);
    animation-timing-function: cubic-bezier(0, 0, 0.2, 1);
  }
}

@keyframes pulse {

  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: .5;
  }
}

/* 添加按钮hover效果 */
.el-button {
  transition: all 0.3s ease;
}

.el-button:hover {
  transform: translateY(-2px);
}

/* 确保渐变色按钮的文字颜色 */
.el-button--success {
  color: white !important;
}
</style>