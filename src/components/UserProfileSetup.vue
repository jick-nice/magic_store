<template>
  <div class="profile-setup-container" v-if="visible">
    <div class="profile-setup-box">
      <div class="close-button" @click="handleClose">
        <el-icon :size="16">
          <Close />
        </el-icon>
      </div>
      <LineView dir="row" jus="center" ali="" gap="" height="" width="" margin="4px 0" padding="">
        <TextView size="24px" weight="bold" family="A" textAlign="center">完善个人信息</TextView>
      </LineView>

      <!-- 头像上传 -->
      <div class="form-group">
        <label>头像</label>
        <div class="avatar-upload">
          <img :src="avatar || defaultAvatar" class="avatar-preview" />
          <input type="file" ref="fileInput" @change="handleAvatarChange" accept="image/*" style="display: none" />
          <button class="upload-btn" @click="triggerFileInput">上传头像</button>
        </div>
      </div>

      <!-- 昵称 -->
      <div class="form-group">
        <label>昵称</label>
        <input type="text" v-model="username" placeholder="请输入昵称" />
        <span class="error-message" v-if="usernameError">{{ usernameError }}</span>
      </div>

      <!-- 收货地址 -->
      <div class="form-group">
        <label>收货地址</label>
        <input type="text" v-model="address" placeholder="请输入收货地址" />
        <span class="error-message" v-if="addressError">{{ addressError }}</span>
      </div>

      <!-- 手机号 -->
      <div class="form-group">
        <label>手机号</label>
        <input type="tel" v-model="phoneNumber" placeholder="请输入手机号" maxlength="11" />
        <span class="error-message" v-if="phoneError">{{ phoneError }}</span>
      </div>

      <button class="submit-button" :class="{ 'active': isFormValid }" @click="handleSubmit"
        :disabled="!isFormValid || loading">
        {{ loading ? '保存中...' : '保存' }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, emit } from 'vue'
import { ElMessage } from 'element-plus'
import { Close } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import LineView from './LineView.vue'
import TextView from './TextView.vue'
import axios from '@/utils/request'
const router = useRouter()
defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

const emits = defineEmits(['close', 'profile-updated'])

const loading = ref(false)
const username = ref('')
const address = ref('')
const phoneNumber = ref('')
const avatar = ref('')
const defaultAvatar = 'http://localhost:8080/img/logo.6db78f32.png'

const usernameError = ref('')
const addressError = ref('')
const phoneError = ref('')
const fileInput = ref(null)

const isFormValid = computed(() => {
  return username.value.length >= 2 &&
    address.value.length >= 5 &&
    /^1[3-9]\d{9}$/.test(phoneNumber.value)
})

const validateForm = () => {
  let isValid = true

  if (username.value.length < 2) {
    usernameError.value = '昵称至少需要2个字符'
    isValid = false
  } else {
    usernameError.value = ''
  }

  if (address.value.length < 5) {
    addressError.value = '请输入详细的收货地址'
    isValid = false
  } else {
    addressError.value = ''
  }

  if (!/^1[3-9]\d{9}$/.test(phoneNumber.value)) {
    phoneError.value = '请输入有效的手机号'
    isValid = false
  } else {
    phoneError.value = ''
  }

  return isValid
}

const triggerFileInput = () => {
  fileInput.value.click()
}

const handleAvatarChange = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }

  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过5MB')
    return
  }

  try {
    const formData = new FormData()
    formData.append('file', file)

    const response = await fetch('http://localhost:8081/api/user/upload-avatar', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: formData
    })

    if (!response.ok) {
      throw new Error('上传失败')
    }

    const data = await response.json()
    avatar.value = data.url
    ElMessage.success('头像上传成功')
  } catch (error) {
    console.error('上传头像失败:', error)
    ElMessage.error('上传头像失败，请重试')
  }
}

const handleSubmit = async () => {
  if (!validateForm() || loading.value) return

  loading.value = true
  try {
    const { data } = await axios.put('/user/profile', {
      username: username.value,
      avatar: avatar.value,
      address: {
        address: address.value,
        phoneNumber: phoneNumber.value,
        isDefault: true,
        recipient: username.value
      }
    })

    emits('profile-updated', data)
    ElMessage.success('个人信息保存成功')
    handleClose()
  } catch (error) {
    console.error('保存个人信息失败:', error)
    // request.js 已经处理了错误提示，这里不需要重复处理
  } finally {
    loading.value = false
  }
}

const handleClose = () => {
  username.value = ''
  address.value = ''
  phoneNumber.value = ''
  avatar.value = ''
  usernameError.value = ''
  addressError.value = ''
  phoneError.value = ''
  emit('close')
}

// token 检查函数
const checkToken = () => {
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return false
  }
  return true
}

// 在组件挂载时检查 token
onMounted(() => {
  checkToken()
})
</script>

<style scoped>
.profile-setup-container {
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
  animation: fadeIn 0.3s ease;
}

.profile-setup-box {
  background: white;
  padding: 30px;
  border-radius: 8px;
  width: 400px;
  position: relative;
  animation: slideIn 0.3s ease;
}

.close-button {
  position: absolute;
  top: 20px;
  right: 20px;
  cursor: pointer;
  background: none;
  border: none;
  padding: 5px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
}

.form-group input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.error-message {
  color: #ff4d4f;
  font-size: 12px;
  margin-top: 4px;
  display: block;
}

.submit-button {
  width: 100%;
  padding: 12px;
  background: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s;
}

.submit-button:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.submit-button.active:hover {
  background: #40a9ff;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-preview {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #eee;
}

.upload-btn {
  padding: 8px 16px;
  background: #f0f0f0;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-btn:hover {
  background: #e6e6e6;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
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
</style>
