<template>
  <div id="app">
    <router-view @show-profile-dialog="showProfileDialog = true"></router-view>
    <ProfileEditDialog v-model:visible="showProfileDialog" @profile-updated="handleProfileUpdated"
      @update:visible="showProfileDialog = false" />
    <LoginView v-model:visible="showLoginDialog" @login-success="handleLoginSuccess"
      @switch-to-signup="handleSwitchToSignup" />
    <SignupView v-model:visible="showSignupDialog" @signup-success="handleSignupSuccess"
      @switch-to-login="handleSwitchToLogin" />
  </div>
</template>

<script>
import { ref, onMounted, nextTick } from 'vue'
import ProfileEditDialog from './components/ProfileEditDialog.vue'
import LoginView from './components/LoginView.vue'
import SignupView from './components/SignupView.vue'
import { ElMessage } from 'element-plus'
import axios from '@/utils/request'

export default {
  name: 'App',
  components: {
    ProfileEditDialog,
    LoginView,
    SignupView
  },
  setup() {
    const showProfileDialog = ref(false)
    const showLoginDialog = ref(false)
    const showSignupDialog = ref(false)

    const checkProfileStatus = async () => {
      const token = localStorage.getItem('token')
      if (!token) return

      try {
        const response = await axios.get('/auth/profile-status')
        if (!response.profileCompleted) {
          showProfileDialog.value = true
        }
      } catch (error) {
        // 只记录错误，不显示消息，让 request.js 统一处理
        console.error('获取用户状态失败:', error)
      }
    }

    const handleProfileUpdated = (user) => {
      // 更新本地存储的用户信息
      localStorage.setItem('userInfo', JSON.stringify(user))
      showProfileDialog.value = false
      ElMessage.success('个人资料更新成功')
    }

    const handleLoginSuccess = async (response) => {
      showLoginDialog.value = false
      console.log('登录成功处理:', response)

      // 如果是新用户或用户资料未完善，显示个人资料设置对话框
      if (response.newUser) {
        console.log('显示个人资料设置对话框')
        // 使用nextTick确保在DOM更新后再显示对话框
        nextTick(() => {
          showProfileDialog.value = true
        })
      } else {
        console.log('检查用户状态')
        // 再次检查用户状态，以防万一
        await checkProfileStatus()
      }
    }

    const handleSignupSuccess = async (response) => {
      showSignupDialog.value = false
      // 注册成功后显示个人资料设置对话框
      if (response.newUser) {
        // 使用nextTick确保在DOM更新后再显示对话框
        nextTick(() => {
          showProfileDialog.value = true
        })
      } else {
        // 再次检查用户状态，以防万一
        await checkProfileStatus()
      }
    }

    const handleSwitchToSignup = () => {
      showLoginDialog.value = false
      showSignupDialog.value = true
    }

    const handleSwitchToLogin = () => {
      showSignupDialog.value = false
      showLoginDialog.value = true
    }

    onMounted(() => {
      checkProfileStatus()
    })

    return {
      showProfileDialog,
      showLoginDialog,
      showSignupDialog,
      handleProfileUpdated,
      handleLoginSuccess,
      handleSignupSuccess,
      handleSwitchToSignup,
      handleSwitchToLogin
    }
  }
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
}
</style>
