<template>
  <div class="signup-container" v-if="visible">
    <div class="signup-box">
      <div class="close-button" @click="handleClose">
        <el-icon :size="16">
          <Close />
        </el-icon>
      </div>

      <h2 class="title">{{ step === 1 ? '注册' : '' }}</h2>

      <div class="form-container">
        <!-- Step 1: Email Input -->
        <el-form v-if="step === 1" :model="signupForm" :rules="rules" ref="signupFormRef">
          <el-form-item prop="email">
            <el-input v-model="signupForm.email" placeholder="邮箱" size="large" />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" class="submit-button" :loading="loading" @click="handleContinue" size="large">
              继续
            </el-button>
          </el-form-item>
        </el-form>

        <!-- Step 2: Verification Code -->
        <div v-if="step === 2" class="verification-step">
          <div class="verification-message">
            我们向 {{ signupForm.email }} 发送了一个 6 位数的代码。
            <br>它很快就会过期 — 检查您的收件箱（和垃圾邮件）
          </div>

          <div class="verification-input-wrapper">
            <div class="code-input-container">
              <input v-for="(digit, index) in 6" :key="index" :ref="el => codeInputs[index] = el" type="text"
                maxlength="1" v-model="codeDigits[index]" class="code-digit-input" @input="handleCodeInput(index)"
                @keydown="handleKeydown($event, index)" @paste="handlePaste" />
            </div>
          </div>

          <div class="countdown-wrapper">
            <span v-if="countdown > 0">在 {{ countdown }} 秒内请求新代码</span>
            <span v-else class="resend-link" @click="sendVerificationCode">请求新代码</span>
          </div>

          <el-button type="primary" class="submit-button" :loading="loading" @click="handleSignup" size="large">
            注册
          </el-button>
        </div>

        <div v-if="step === 1" class="divider">
          <span>或</span>
        </div>

        <div v-if="step === 1" class="login-link">
          已有账号？
          <span class="link" @click="goToLogin">登录</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onUnmounted } from 'vue'
import { Close } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from '@/utils/request'

// 定义 props
defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

// 定义 emits
const emit = defineEmits(['close', 'signup-success', 'switch-to-login'])

const step = ref(1)
const signupForm = ref({
  email: ''
})
const signupFormRef = ref(null)  //表单引用
const codeDigits = ref(Array(6).fill(''))
const codeInputs = ref([])
const loading = ref(false)
const countdown = ref(0)
const countdownTimer = ref(null)

const rules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const handleCodeInput = (index) => {
  // 确保输入的是数字
  codeDigits.value[index] = codeDigits.value[index].replace(/[^0-9]/g, '')

  // 自动跳转到下一个输入框
  if (codeDigits.value[index] && index < 5) {
    codeInputs.value[index + 1]?.focus()
  }
}

const handleKeydown = (event, index) => {
  // 处理退格键
  if (event.key === 'Backspace' && !codeDigits.value[index] && index > 0) {
    codeDigits.value[index - 1] = ''
    codeInputs.value[index - 1]?.focus()
  }
}

const handlePaste = (event) => {
  event.preventDefault()
  const pastedText = event.clipboardData.getData('text')
  const numbers = pastedText.replace(/[^0-9]/g, '').slice(0, 6)

  numbers.split('').forEach((num, index) => {
    if (index < 6) {
      codeDigits.value[index] = num
    }
  })

  // 聚焦到最后一个非空输入框的下一个输入框
  const nextEmptyIndex = codeDigits.value.findIndex(digit => !digit)
  if (nextEmptyIndex !== -1 && nextEmptyIndex < 6) {
    codeInputs.value[nextEmptyIndex]?.focus()
  }
}

const handleClose = () => {
  step.value = 1
  signupForm.value.email = ''
  codeDigits.value = Array(6).fill('')
  clearInterval(countdownTimer.value)
  countdown.value = 0
  emit('close')
}

const goToLogin = () => {
  handleClose()
  emit('switch-to-login')
}

const sendVerificationCode = async () => {
  if (!signupForm.value.email) {
    ElMessage({
      message: '请输入邮箱地址',
      type: 'warning',
      duration: 2000
    })
    return
  }

  if (countdown.value > 0) {
    return
  }

  try {
    const response = await axios.post('/auth/send-code', {
      email: signupForm.value.email
    });

    ElMessage.success(response?.message || '验证码发送成功')

    // Start countdown
    countdown.value = 60
    countdownTimer.value = setInterval(() => {
      if (countdown.value > 0) {
        countdown.value--
      }
      if (countdown.value <= 0) {
        clearInterval(countdownTimer.value)
        countdownTimer.value = null
      }
    }, 1000)

  } catch (error) {
    console.error('发送验证码错误:', error)
    if (error.response?.data?.message) {
      ElMessage.error(error.response.message)
    } else {
      ElMessage.error('验证码发送失败')
    }
  }
}

const handleContinue = async () => {
  if (!signupForm.value.email) {
    ElMessage.warning('请输入邮箱地址')
    return
  }

  const formEl = signupFormRef.value
  if (!formEl) return

  try {
    await formEl.validate()
    step.value = 2
    sendVerificationCode()
  } catch (error) {
    console.error('表单验证错误:', error)
  }
}

const handleSignup = async () => {
  if (loading.value) return
  if (!codeDigits.value.every(digit => digit)) {
    ElMessage.warning('请输入完整的验证码')
    return
  }

  loading.value = true
  try {
    const response = await axios.post('/auth/register', {
      email: signupForm.value.email,
      code: codeDigits.value.join('')
    })

    if (!response?.token) {
      throw new Error('注册响应中没有找到 token')
    }

    // 保存用户信息和token
    localStorage.setItem('token', response.token)
    localStorage.setItem('userInfo', JSON.stringify(response.user))

    ElMessage.success(response?.message || '注册成功')
    emit('signup-success', { ...response, newUser: true })
    handleClose()
  } catch (error) {
    console.error('注册错误:', error)
    if (error.response?.message) {
      ElMessage.error(error.response.message)
    } else {
      ElMessage.error('注册失败，请重试')
    }
  } finally {
    loading.value = false
  }
}

// 组件卸载前清理定时器
onUnmounted(() => {
  if (countdownTimer.value) {
    clearInterval(countdownTimer.value)
  }
})
</script>

<style scoped>
.signup-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: rgba(0, 0, 0, 0.6);
  z-index: 1000;
}

.signup-box {
  position: relative;
  width: 400px;
  background: white;
  border-radius: 12px;
  padding: 32px;
  font-family: 'A';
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
  font-weight: bold;
  text-align: center;
  margin-bottom: 32px;
  font-family: 'A';
}

.form-container {
  margin-top: 24px;
}

.submit-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  background-color: rgb(16, 137, 16);
  border: none;
}

.submit-button:hover {
  background-color: rgb(13, 115, 13);
}

.divider {
  display: flex;
  align-items: center;
  text-align: center;
  margin: 20px 0;
  color: #666;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  border-bottom: 1px solid #ddd;
}

.divider span {
  padding: 0 10px;
  font-size: 14px;
}

.login-link {
  text-align: center;
  font-size: 14px;
  color: #666;
}

.link {
  color: rgb(16, 137, 16);
  cursor: pointer;
  margin-left: 4px;
}

.link:hover {
  text-decoration: underline;
}

:deep(.el-input__wrapper) {
  padding: 4px 12px;
}

:deep(.el-input__inner) {
  height: 40px;
  font-size: 16px;
}

.verification-step {
  text-align: center;
  padding: 0 20px;
}

.verification-message {
  color: #333;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 20px;
  text-align: left;
}

.verification-input-wrapper {
  margin: 16px 0;
}

.code-input-container {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  margin: 0 auto;
}

.code-digit-input {
  width: 40px;
  height: 48px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  text-align: center;
  font-size: 16px;
  color: #333;
  background: transparent;
  transition: all 0.3s;
  padding: 0;
  box-sizing: border-box;
}

.code-digit-input:hover {
  border-color: #c0c4cc;
}

.code-digit-input:focus {
  outline: none;
  border-color: #108910;
  box-shadow: 0 0 0 2px rgba(16, 137, 16, .1);
}

.countdown-wrapper {
  text-align: left;
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}

.resend-link {
  color: #108910;
  cursor: pointer;
  transition: color 0.2s;
}

.resend-link:hover {
  color: #0c6f0c;
}
</style>
