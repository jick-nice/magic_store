<template>
  <div class="settings-view">
    <el-container>
      <el-header style="padding: 0;">
        <HeaderView />
      </el-header>
      <el-container>
        <el-aside width="36vh" class="aside-scrollable">
          <SettingsMenu />
        </el-aside>
        <el-main class="main-scrollable">
          <div class="settings-container">

            <div class="settings-section">
              <div class="section-title">账户信息</div>
              <div class="setting-item">
                <div class="item-label">电子邮箱地址</div>
                <div class="item-content">
                  <span>{{ userInfo.email }}</span>
                  <div class="edit-link" @click="handleEditEmail">修改</div>
                </div>
              </div>
            </div>

            <div class="settings-section">
              <div class="section-title">个人信息</div>
              <div class="setting-item">
                <div class="item-label">昵称{{ (defaultUserNameInfo ? ' (默认)' : '') }}</div>
                <div class="item-content">
                  <span>{{ userInfo.username }}</span>
                  <div class="edit-link" @click="handleEditUserName">修改</div>
                </div>
              </div>
              <div class="setting-item">
                <div class="item-label">头像{{ (defaultAvatarInfo ? ' (默认)' : '') }}</div>
                <div class="item-content">
                  <el-avatar :size="50" :src="userInfo.avatar ? `${baseURL}${userInfo.avatar}` : defaultAvatar" />
                  <input type="file" ref="fileInput" @change="handleAvatarChange" accept="image/*"
                    style="display: none" />
                  <div class="edit-link" @click="triggerFileInput">修改</div>
                </div>
              </div>
            </div>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <!-- 邮箱修改对话框 -->
    <el-dialog v-model="dialogs.email" title="修改邮箱" width="30%" center align-center>
      <div class="dialog-content">
        <!-- Step 1: Email Input -->
        <TextView size="" color="" weight="">修改邮箱</TextView>
        <template v-if="emailStep === 1">
          <el-form :model="editForm" :rules="emailRules" ref="emailFormRef">
            <el-form-item prop="email">
              <el-input v-model="editForm.email" placeholder="请输入新的邮箱地址" size="large" />
            </el-form-item>
          </el-form>
        </template>

        <!-- Step 2: Verification Code -->
        <template v-if="emailStep === 2">
          <div class="verification-message">
            我们向 {{ editForm.email }} 发送了一个 6 位数的代码。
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
            <span v-if="countDown > 0">在 {{ countDown }} 秒内请求新代码</span>
            <span v-else class="resend-link" @click="sendVerificationCode">请求新代码</span>
          </div>
        </template>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <div class="dialog-btn btn-default" @click="closeDialog('email')">取消</div>
          <template v-if="emailStep === 1">
            <div class="dialog-btn btn-success" :class="{ 'btn-disabled': !isValidEmail }" @click="handleEmailContinue">
              继续</div>
          </template>
          <template v-if="emailStep === 2">
            <div class="dialog-btn btn-success" :class="{ 'btn-disabled': !isValidCode }" @click="saveEmail">确认</div>
          </template>
        </div>
      </template>
    </el-dialog>

    <!-- 昵称修改对话框 -->
    <el-dialog v-model="dialogs.username" title="" width="30%" center align-center>
      <div class="dialog-content">
        <TextView size="" color="" weight="">修改昵称</TextView>
        <el-input v-model="editForm.username" placeholder="请输入新的昵称" />
      </div>
      <template #footer>
        <div class="dialog-footer">
          <div class="dialog-btn btn-default" @click="closeDialog('username')">取消</div>
          <div class="dialog-btn btn-success" :class="{ 'btn-disabled': !editForm.username }" @click="saveUserName">确认
          </div>
        </div>
      </template>
    </el-dialog>
    <ProfileEditDialog v-model:visible="showProfileDialog" @profile-updated="handleProfileUpdated"
      @update:visible="showProfileDialog = false" />
  </div>
</template>


<script>
import HeaderView from '@/components/Header.vue'
import SettingsMenu from '@/components/SettingsMenu.vue'
import ProfileEditDialog from '@/components/ProfileEditDialog.vue'
import magic_store from "./images/magic_store.png"
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

export default {
  name: 'AccountSettings',
  components: {
    HeaderView,
    SettingsMenu,
    ProfileEditDialog
  },
  data() {
    return {
      showProfileDialog: false,
      baseURL: 'http://localhost:8081',  // 移除 /api，因为头像 URL 已经包含了
      defaultAvatar: magic_store,
      userInfo: {
        email: '',
        username: '',
        avatar: ''
      },
      dialogs: {
        email: false,
        username: false
      },
      emailStep: 1,
      editForm: {
        email: '',
        username: ''
      },
      verificationCode: ['', '', '', '', '', ''],
      countdown: 0,
      timer: null,
      emailRules: {
        email: [
          { required: true, message: '请输入邮箱地址', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
        ]
      },
      fileInput: null,
      codeDigits: Array(6).fill(''),
      codeInputs: [],
      countDown: 0,
      countDownTimer: null,
      defaultUserNameInfo: false,
      defaultAvatarInfo: false
    }
  },
  computed: {
    isValidEmail() {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      return emailRegex.test(this.editForm.email)
    },
    isValidCode() {
      return this.codeDigits.every(digit => digit !== '')
    }
  },
  methods: {
    handleProfileUpdated(user) {
      // 更新本地存储的用户信息
      localStorage.setItem('userInfo', JSON.stringify(user))
      this.showProfileDialog = false
      ElMessage.success('个人资料更新成功')
      this.fetchUserInfo() // 重新获取用户信息
    },
    handleCodeInput(index) {
      this.codeDigits[index] = this.codeDigits[index].replace(/[^0-9]/g, '')
      if (this.codeDigits[index] && index < 5) {
        this.codeInputs[index + 1]?.focus()
      }
    },
    handleKeydown(event, index) {
      if (event.key === 'Backspace' && !this.codeDigits[index] && index > 0) {
        this.codeDigits[index - 1] = ''
        this.codeInputs[index - 1]?.focus()
      }
    },
    handlePaste(event) {
      event.preventDefault()
      const pastedText = event.clipboardData.getData('text')
      const numbers = pastedText.replace(/[^0-9]/g, '').slice(0, 6)
      numbers.split('').forEach((num, index) => {
        if (index < 6) {
          this.codeDigits[index] = num
        }
      })
      const nextEmptyIndex = this.codeDigits.findIndex(digit => !digit)
      if (nextEmptyIndex !== -1 && nextEmptyIndex < 6) {
        this.codeInputs[nextEmptyIndex]?.focus()
      }
    },
    async handleEmailContinue() {
      const formEl = this.$refs.emailFormRef
      if (!formEl || this.editForm.email == this.userInfo.email) {
        ElMessage.warning('邮箱输入有误！')
        return;
      }
      try {
        await formEl.validate()
        this.emailStep = 2
        this.sendVerificationCode()
      } catch (error) {
        console.error('表单验证错误:', error)
      }
    },
    async sendVerificationCode() {
      if (this.countDown > 0) return

      try {
        await request.post('/auth/send-code', {
          email: this.editForm.email,
          type: 'email_change'
        })

        ElMessage.success('验证码已发送')
        this.countDown = 60
        this.countDownTimer = setInterval(() => {
          if (this.countDown > 0) {
            this.countDown--
          } else {
            clearInterval(this.countDownTimer)
          }
        }, 1000)
      } catch (error) {
        console.error('发送验证码失败:', error)
        ElMessage.error(error.message || '发送验证码失败')
      }
    },
    async saveEmail() {
      try {
        const response = await request.put('/user/profile', {
          email: this.editForm.email
        })

        if (response.data.requireRelogin) {
          ElMessage.info(response.data.message)
          // 清除登录状态
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          // 关闭对话框
          this.closeDialog('email')
          // 延迟跳转到登录页面，让用户有时间看到提示消息
          setTimeout(() => {
            this.$router.push('/login')
          }, 1500)
        } else {
          ElMessage.success('邮箱修改成功')
          this.closeDialog('email')
          this.fetchUserInfo()
        }
      } catch (error) {
        console.error('修改邮箱失败:', error)
        ElMessage.error(error.response?.data || '修改邮箱失败')
      }
    },
    handleEditUserName() {
      this.editForm.username = this.userInfo.username
      this.dialogs.username = true
    },
    handleEditEmail() {
      this.editForm.email = this.userInfo.email
      this.dialogs.email = true
    },
    async saveUserName() {
      try {
        await request.put('/user/profile', {
          username: this.editForm.username
        })

        ElMessage.success('昵称修改成功')
        this.defaultUserNameInfo = false
        this.closeDialog('username')
        this.fetchUserInfo()
      } catch (error) {
        console.error('修改昵称失败:', error)
        ElMessage.error(error.message || '修改昵称失败')
      }
    },
    triggerFileInput() {
      this.$refs.fileInput.click()
    },
    async handleAvatarChange(event) {
      const file = event.target.files[0]
      if (!file) return

      const isImage = file.type.startsWith('image/')
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isImage) {
        ElMessage.error('只能上传图片文件')
        return
      }
      if (!isLt2M) {
        ElMessage.error('图片大小不能超过 2MB')
        return
      }

      try {
        const formData = new FormData()
        formData.append('file', file)

        const response = await request.post('/user/upload-avatar', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })

        if (response.avatar) {
          ElMessage.success('头像上传成功')
          this.defaultAvatarInfo = false
          this.fetchUserInfo()
        } else {
          ElMessage.error('头像上传失败')
        }
      } catch (error) {
        console.error('上传头像失败:', error)
        ElMessage.error(error.message || '上传头像失败')
      }
    },
    handleEdit(type) {
      if (type === 'email') {
        this.editForm.email = this.userInfo.email
      } else if (type === 'username') {
        this.editForm.username = this.userInfo.username
      }
      this.dialogs[type] = true
    },
    closeDialog(type) {
      if (type === 'email') {
        this.emailStep = 1
        this.editForm.email = ''
        this.codeDigits = Array(6).fill('')
        if (this.countDownTimer) {
          clearInterval(this.countDownTimer)
          this.countDown = 0
        }
      } else if (type === 'username') {
        this.editForm.username = ''
      }
      this.dialogs[type] = false
    },
    async fetchUserInfo() {
      try {
        const response = await request.get('/user/profile')
        if (response.code == 'PROFILE_INCOMPLETE') {
          ElMessage.warning(response.message);
          this.defaultUserNameInfo = true
          this.defaultAvatarInfo = true
          this.userInfo = response.data
          return;
        }
        this.userInfo = response
      } catch (error) {
        console.error('获取用户信息失败:', error)
      }
    }
  },
  mounted() {
    this.fetchUserInfo()
  },
  beforeUnmount() {
    if (this.countDownTimer) {
      clearInterval(this.countDownTimer)
    }
  }
}
</script>

<style scoped>
.settings-view {
  height: 100vh;
  background-color: #f7f8fa;
}

.main-scrollable {
  overflow-y: auto;
  height: calc(100vh - 60px);
  padding: 24px;
  background-color: #f7f8fa;
}

.aside-scrollable {
  overflow-y: auto;
  height: calc(100vh - 60px);
  border-right: 1px solid #f0f0f0;
}

.settings-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.settings-title {
  font-size: 24px;
  font-weight: 500;
  color: #333;
  margin-bottom: 24px;
}

.settings-section {
  background: white;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 24px;
}

.section-title {
  font-weight: bold;
  font-size: 16px;
  margin-bottom: 16px;
  text-align: left;
}

.setting-item {
  margin-bottom: 16px;
  text-align: left;
}

.setting-item:last-child {
  margin-bottom: 0;
}

.item-label {
  color: #777676;
  font-size: 14px;
  margin-bottom: 8px;
  text-align: left;
}

.item-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 14px;
}

.edit-link {
  color: rgb(16, 137, 16);
  font-size: 14px;
  cursor: pointer;
}

.edit-link:hover {
  color: rgb(20, 160, 20);
}

.dialog-btn {
  border-radius: 4px;
  display: inline-flex;
  justify-content: center;
  align-items: center;
  padding: 8px 15px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 70px;
  height: 32px;
  box-sizing: border-box;
}

.btn-default {
  background-color: #fff;
  border: 1px solid #dcdfe6;
  color: #606266;
}

.btn-default:hover {
  color: rgb(16, 137, 16);
  border-color: rgb(16, 137, 16);
  background-color: #fff;
}

.btn-success {
  background-color: rgb(16, 137, 16);
  border: 1px solid rgb(16, 137, 16);
  color: #fff;
}

.btn-success:hover {
  background-color: rgb(20, 160, 20);
  border-color: rgb(20, 160, 20);
}

.btn-disabled {
  background-color: #b3e19d !important;
  border-color: #b3e19d !important;
  color: #fff !important;
  cursor: not-allowed !important;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0 20px 20px;
}

.dialog-content {
  padding: 32px 20px 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dialog-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  text-align: center;
  margin-bottom: 4px;
}

.dialog-close {
  position: absolute;
  top: 16px;
  right: 16px;
  font-size: 20px;
  cursor: pointer;
  color: #333;
  transition: color 0.3s;
  z-index: 10;
}

:deep(.el-dialog) {
  position: relative;
  border-radius: 8px;
  padding: 0 !important;
}

:deep(.el-dialog__header) {
  padding: 0 !important;
  margin: 0 !important;
}

:deep(.el-dialog__title) {
  display: none;
}

:deep(.el-dialog__body) {
  padding: 0 !important;
}

:deep(.el-dialog__headerbtn) {
  display: none;
}

:deep(.el-switch) {
  --el-switch-on-color: rgb(16, 137, 16);
}

:deep(.el-button) {
  &:hover {
    color: rgb(16, 137, 16);
    border-color: rgb(16, 137, 16);
  }
}

:deep(.el-button--success) {
  --el-button-bg-color: rgb(16, 137, 16);
  --el-button-border-color: rgb(16, 137, 16);
  --el-button-hover-bg-color: rgb(20, 160, 20);
  --el-button-hover-border-color: rgb(20, 160, 20);
}

:deep(.el-button--primary) {
  background-color: rgb(16, 137, 16);
  border-color: rgb(16, 137, 16);
}

:deep(.el-button--primary:hover) {
  background-color: rgb(20, 160, 20);
  border-color: rgb(20, 160, 20);
}

:deep(.el-button--text) {
  color: rgb(16, 137, 16);
}

:deep(.el-button--text:hover) {
  color: rgb(20, 160, 20);
}

:deep(.el-dialog__footer .el-button--default) {
  border-color: rgb(16, 137, 16);
  color: rgb(16, 137, 16);
}

:deep(.el-dialog__footer .el-button--default:hover) {
  background-color: rgba(16, 137, 16, 0.1);
  border-color: rgb(20, 160, 20);
  color: rgb(20, 160, 20);
}

:deep(.el-input__wrapper) {
  &.is-focus {
    box-shadow: 0 0 0 1px rgb(16, 137, 16) inset !important;
  }

  &:hover {
    box-shadow: 0 0 0 1px rgb(16, 137, 16) inset !important;
  }
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px rgb(16, 137, 16) inset !important;
}

.code-inputs {
  display: flex;
  gap: 12px;
  margin-top: 16px;
}

.code-inputs input {
  width: 40px;
  height: 40px;
  text-align: center;
  font-size: 24px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 0;
}

.count-down {
  font-size: 14px;
  color: #666;
  margin-top: 16px;
}

.avatar-preview {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  margin-right: 20px;
}

.verification-message {
  text-align: center;
  color: #606266;
  margin-bottom: 24px;
  line-height: 1.6;
}

.verification-input-wrapper {
  display: flex;
  justify-content: center;
  margin-bottom: 24px;
}

.code-input-container {
  display: flex;
  gap: 8px;
}

.code-digit-input {
  width: 40px;
  height: 40px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  text-align: center;
  font-size: 18px;
  color: #333;
  transition: all 0.3s;
}

.code-digit-input:focus {
  border-color: rgb(16, 137, 16);
  outline: none;
}

.countdown-wrapper {
  text-align: center;
  color: #909399;
  margin-bottom: 24px;
  font-size: 14px;
}

.resend-link {
  color: rgb(16, 137, 16);
  cursor: pointer;
  transition: color 0.3s;
}

.resend-link:hover {
  color: rgb(20, 160, 20);
}
</style>
