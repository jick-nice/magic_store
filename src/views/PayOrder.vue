<template>
  <div class="pay-container">
    <div class="pay-content">
      <div class="order-info">
        <h2>订单支付</h2>
        <div class="order-detail">
          <p>订单号：{{ orderId }}</p>
          <p>支付金额：¥{{ totalAmount }}</p>
          <p>商品描述：{{ subject }}</p>
        </div>
      </div>
      <!-- 支付宝支付表单将被插入这里 -->
      <div v-html="payForm" class="pay-form"></div>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'PayOrder',
  data() {
    return {
      orderId: '',
      totalAmount: '',
      subject: '',
      payForm: ''
    }
  },
  created() {
    // 从路由参数获取订单信息
    const { orderId, totalAmount, subject } = this.$route.query
    this.orderId = orderId
    this.totalAmount = totalAmount
    this.subject = subject
    
    // 创建支付
    this.createPayment()
  },
  methods: {
    async createPayment() {
      try {
        const response = await request.post('/pay/create', {
          orderId: this.orderId,
          totalAmount: this.totalAmount,
          subject: this.subject
        })
        
        if (response.code === 200) {
          // 设置支付宝返回的表单
          this.payForm = response.data
          // 自动提交表单
          this.$nextTick(() => {
            document.forms[0].submit()
          })
        }
      } catch (error) {
        console.error('创建支付失败:', error)
        this.$message.error('创建支付失败')
      }
    }
  }
}
</script>

<style scoped>
.pay-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.pay-content {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.order-info {
  margin-bottom: 20px;
}

.order-detail {
  margin-top: 10px;
}

.order-detail p {
  margin: 5px 0;
  color: #666;
}
</style> 