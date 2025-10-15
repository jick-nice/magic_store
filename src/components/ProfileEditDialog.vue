<template>
  <div class="profile-edit-container" v-if="dialogVisible">
    <div class="profile-edit-box">
      <div class="close-button" @click="handleClose">
        <el-icon :size="16">
          <Close />
        </el-icon>
      </div>

      <LineView dir="row" jus="center" ali="" gap="" height="" width="" margin="4px 0" padding="">
        <TextView size="24px" weight="bold" family="A" textAlign="center">完善个人资料</TextView>
      </LineView>

      <div class="form-container">
        <div class="avatar-upload">
          <div class="avatar-uploader" @click="triggerFileInput">
            <img v-if="form.avatar" :src="form.avatar" class="avatar" />
            <div v-else class="avatar-placeholder">
              <el-icon :size="24">
                <Plus />
              </el-icon>
              <span>上传头像</span>
            </div>
          </div>
          <input type="file" ref="fileInput" style="display: none" accept="image/*" @change="handleAvatarChange" />
          <div class="upload-tip">支持 jpg、png 格式，大小不超过 2MB</div>
        </div>

        <div class="form-group">
          <input type="text" v-model="form.username" placeholder="请输入用户名" @input="validateUsername" />
          <span class="error-message" v-if="usernameError">{{ usernameError }}</span>
        </div>

        <button class="submit-button" :class="{ 'active': isFormValid }" @click="handleSubmit"
          :disabled="!isFormValid || loading">
          {{ loading ? '提交中...' : '确认' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, } from 'vue'
import { ElMessage } from 'element-plus'
import LineView from './LineView.vue'
import TextView from './TextView.vue'
import axios from '@/utils/request'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:visible', 'profile-updated'])

const dialogVisible = ref(props.visible)
const loading = ref(false)
const fileInput = ref(null)
const usernameError = ref('')

const form = ref({
  username: '',
  avatar: ''
})

const isFormValid = computed(() => {
  return form.value.username.length >= 2 &&
    form.value.username.length <= 20 &&
    form.value.avatar &&
    !usernameError.value
})

const validateUsername = () => {
  if (!form.value.username) {
    usernameError.value = '请输入用户名'
  } else if (form.value.username.length < 2) {
    usernameError.value = '用户名至少2个字符'
  } else if (form.value.username.length > 20) {
    usernameError.value = '用户名最多20个字符'
  } else {
    usernameError.value = ''
  }
}

const triggerFileInput = () => {
  fileInput.value.click()
}

const handleAvatarChange = (event) => {
  const file = event.target.files[0]
  if (!file) return

  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.warning('只能上传图片文件')
    return
  }
  if (!isLt2M) {
    ElMessage.warning('图片大小不能超过 2MB')
    return
  }

  // 压缩图片
  const compressImage = (file) => {
    return new Promise((resolve) => {
      const reader = new FileReader()
      reader.readAsDataURL(file)
      reader.onload = (e) => {
        const img = new Image()
        img.src = e.target.result
        img.onload = () => {
          const canvas = document.createElement('canvas')
          let width = img.width
          let height = img.height

          // 设置最大尺寸
          const maxSize = 800
          if (width > maxSize || height > maxSize) {
            if (width > height) {
              height = Math.round((height * maxSize) / width)
              width = maxSize
            } else {
              width = Math.round((width * maxSize) / height)
              height = maxSize
            }
          }

          canvas.width = width
          canvas.height = height
          const ctx = canvas.getContext('2d')
          ctx.drawImage(img, 0, 0, width, height)

          // 压缩为 JPEG 格式，质量 0.6
          const compressedDataUrl = canvas.toDataURL('image/jpeg', 0.6)
          resolve(compressedDataUrl)
        }
      }
    })
  }

  compressImage(file).then(compressedDataUrl => {
    form.value.avatar = compressedDataUrl
  }).catch(error => {
    console.error('Error compressing image:', error)
  })
}

const handleSubmit = async () => {
  if (!isFormValid.value) return

  try {
    loading.value = true
    const response = await axios.put('/auth/profile', form.value)

    // 保存新的token和用户信息
    if (response?.token) {
      localStorage.setItem('token', response.token)
    }
    if (response?.user) {
      localStorage.setItem('userInfo', JSON.stringify(response.user))
    }

    ElMessage.success(response?.message || '个人资料更新成功')
    emit('profile-updated', response.user)
    handleClose(true) //参数表示成功更新
  } catch (error) {
    console.error('更新失败:', error)
    ElMessage.error(error.response?.message || '更新失败，请重试')
  } finally {
    loading.value = false
  }
}

const handleClose = (forceClose = false) => {
  if (!forceClose && (!form.value.username || !form.value.avatar)) {
    ElMessage.warning('个人资料为默认信息，请更改！')
    return
  }
  form.value = {
    username: '',
    avatar: ''
  }
  usernameError.value = ''
  dialogVisible.value = false
  emit('update:visible', false)
}

// Watch props
watch(
  () => props.visible,
  (newVal) => {
    dialogVisible.value = newVal
  }
)

// Watch dialogVisible
watch(
  () => dialogVisible.value,
  (newVal) => {
    if (!newVal) {
      handleClose()
    }
  }
)
</script>

<style scoped>
.profile-edit-container {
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

.profile-edit-box {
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

.form-container {
  margin-top: 20px;
}

.avatar-upload {
  text-align: center;
  margin-bottom: 24px;
}

.avatar-uploader {
  width: 120px;
  height: 120px;
  border: 2px dashed #e0e0e0;
  border-radius: 50%;
  cursor: pointer;
  margin: 0 auto;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  transition: all 0.3s;
}

.avatar-uploader:hover {
  border-color: #108910;
}

.avatar-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #999;
}

.avatar-placeholder span {
  margin-top: 8px;
  font-size: 14px;
}

.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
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

.error-message {
  color: #f56c6c;
  font-size: 12px;
  margin-top: 4px;
  display: block;
  text-align: left;
}

.submit-button {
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

.submit-button.active {
  background-color: #108910;
  cursor: pointer;
}

.submit-button.active:hover {
  background-color: #0c6f0c;
}
</style>
