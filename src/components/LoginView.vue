<template>
  <div class="login-container" v-if="isVisible">
    <div class="login-box">
      <div class="close-button" @click="handleClose">
        <el-icon :size="16">
          <Close />
        </el-icon>
      </div>
      <LineView dir="row" jus="center" ali="" gap="" height="" width="" margin="4px 0" padding="">
        <TextView size="24px" weight="bold" family="A" textAlign="center">登录</TextView>
      </LineView>
      <div class="form-group" style="margin-top: 24px;">
        <input type="email" v-model="email" placeholder="请输入邮箱" @input="validateEmail" />
        <span class="error-message" v-if="emailError">{{ emailError }}</span>
      </div>
      <div class="form-group verification-group">
        <div class="verification-input-group">
          <input type="text" v-model="verificationCode" placeholder="请输入验证码" maxlength="6" />
          <button class="send-code-btn" :class="{ 'disabled': countdown > 0 || !isValidEmail }" @click="handleSendCode"
            :disabled="countdown > 0 || !isValidEmail">
            <span v-if="countdown > 0">重新发送 ({{ countdown }}s)</span>
            <span v-else>发送验证码</span>
          </button>
        </div>
        <span class="error-message" v-if="codeError">{{ codeError }}</span>
      </div>
      <button class="login-button" :class="{ 'active': isFormValid }" @click="handleLogin" :disabled="!isFormValid">
        登录
      </button>
      <div class="additional-options">
        <span class="register-link" @click="goToSignup">注册账号</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onBeforeUnmount, getCurrentInstance } from 'vue'
import { ElMessage } from 'element-plus'
import { Close } from '@element-plus/icons-vue'
import LineView from './LineView.vue'
import TextView from './TextView.vue'
import axios from '@/utils/request'

// Props
const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

// 获取全局属性
const { proxy } = getCurrentInstance()

// 使用 props.visible 来控制组件的显示
const isVisible = computed(() => props.visible)
const loading = ref(false)  // loading 状态
const email = ref('')
const verificationCode = ref('')
const emailError = ref('')
const codeError = ref('')
const countdown = ref(0)
let countdownTimer = null

const emit = defineEmits(['close', 'login-success', 'switch-to-signup'])

const isValidEmail = computed(() => {
  const emailRegex = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$/
  return emailRegex.test(email.value)
})

const isFormValid = computed(() => {
  return isValidEmail.value && verificationCode.value.length === 6
})

const validateEmail = () => {
  if (!email.value) {
    emailError.value = '请输入邮箱'
  } else if (!isValidEmail.value) {
    emailError.value = '请输入有效的邮箱地址'
  } else {
    emailError.value = ''
  }
}

const handleClose = () => {
  email.value = ''
  verificationCode.value = ''
  emailError.value = ''
  codeError.value = ''
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
  countdown.value = 0
  emit('close')
}

const goToSignup = () => {
  handleClose()
  emit('switch-to-signup')
}

const handleSendCode = async () => {
  if (!isValidEmail.value || countdown.value > 0) return

  try {
    loading.value = true
    const response = await axios.post('/auth/send-code', { email: email.value })
    if (response && response.code === 'SUCCESS') {
      ElMessage.success(response.message || '验证码已发送到您的邮箱')
      startCountdown()
    } else {
      throw new Error(response?.message || '发送验证码失败')
    }
  } catch (error) {
    console.error('发送验证码失败:', error)
    const errorMessage = error.response?.data?.message || error.message || '发送验证码失败，请重试'
    ElMessage.error(errorMessage)
  } finally {
    loading.value = false
  }
}

const startCountdown = () => {
  countdown.value = 60
  countdownTimer = setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--
    }
    if (countdown.value <= 0) {
      clearInterval(countdownTimer)
      countdownTimer = null
    }
  }, 1000)
}

const handleLogin = async () => {
  if (!isFormValid.value) return
  if (loading.value) return

  loading.value = true
  try {
    const response = await axios.post('/auth/login', {
      email: email.value,
      code: verificationCode.value
    })

    console.log('登录响应:', response)

    if (!response?.accessToken) {
      throw new Error('登录响应中没有找到 token')
    }

    // 保存用户信息和token
    localStorage.setItem('token', response.accessToken)
    localStorage.setItem('userInfo', JSON.stringify(response.user || {}))

    ElMessage.success('登录成功')

    // 确保正确传递 newUser 标志，添加空值检查
    const isNewUser = response.newUser || (response.user && !response.user.profileCompleted)
    console.log('用户状态:', { isNewUser, response })

    // 使用 proxy.$eventBus 发送事件
    proxy.$eventBus.emit('login-success', {
      token: response.accessToken,
      user: response.user || {},
      newUser: isNewUser
    })
    handleClose()
  } catch (error) {
    console.error('登录错误:', error)
    const errorMessage = error.response?.message || '登录失败，请重试'
    ElMessage.error(errorMessage)
  } finally {
    loading.value = false
  }
}

// 组件卸载前清理定时器
onBeforeUnmount(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped>
.login-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.login-box {
  position: relative;
  width: 400px;
  background: white;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    transform: translateY(-20px);
    opacity: 0;
  }

  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.close-button {
  position: absolute;
  top: 16px;
  right: 16px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.2s;
}

.close-button:hover {
  background-color: rgba(0, 0, 0, 0.05);
}

.title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 32px;
  text-align: center;
}

.form-group {
  margin-bottom: 24px;
}

.form-group label {
  display: block;
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.form-group input {
  width: 100%;
  height: 44px;
  padding: 0 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  transition: all 0.2s;
  outline: none;
}

.form-group input:focus {
  border-color: #108910;
  box-shadow: 0 0 0 4px rgba(16, 137, 16, 0.1);
}

.verification-group {
  margin-bottom: 32px;
}

.verification-input-group {
  display: flex;
  gap: 12px;
}

.verification-input-group input {
  flex: 1;
}

.send-code-btn {
  width: 120px;
  height: 44px;
  border: none;
  border-radius: 8px;
  background-color: #108910;
  color: white;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.send-code-btn:hover:not(.disabled) {
  background-color: #0c6f0c;
}

.send-code-btn.disabled {
  background-color: #e0e0e0;
  cursor: not-allowed;
}

.error-message {
  display: block;
  font-size: 12px;
  color: #ff4d4f;
  margin-top: 8px;
}

.login-button {
  width: 100%;
  height: 44px;
  border: none;
  border-radius: 8px;
  background-color: #e0e0e0;
  color: #fff;
  font-size: 16px;
  font-weight: 500;
  cursor: not-allowed;
  transition: all 0.2s;
}

.login-button.active {
  background-color: #108910;
  cursor: pointer;
}

.login-button.active:hover {
  background-color: #0c6f0c;
}

.additional-options {
  margin-top: 24px;
  text-align: center;
}

.register-link {
  color: #108910;
  font-size: 14px;
  cursor: pointer;
  transition: color 0.2s;
}

.register-link:hover {
  color: #0c6f0c;
  text-decoration: underline;
}
</style>
