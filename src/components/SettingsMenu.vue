<template>
  <div class="settings-menu">
    <el-row class="back-row" @click="$router.push('/shop')">
      <el-icon>
        <ArrowLeft />
      </el-icon>
      <span>返回</span>
    </el-row>

    <div class="menu-list">
      <router-link to="/account" class="menu-item" active-class="active" @click="checkProfileStatus">
        <el-icon>
          <Setting />
        </el-icon>
        <span>账户设置</span>
      </router-link>

      <router-link to="/address" class="menu-item" active-class="active" @click="checkProfileStatus">
        <el-icon>
          <Location />
        </el-icon>
        <span>地址管理</span>
      </router-link>

      <router-link to="/business-register" class="menu-item" active-class="active" @click="checkProfileStatus">
        <el-icon>
          <ShoppingBag />
        </el-icon>
        <span>商家注册</span>
      </router-link>

      <div class="menu-item" @click="handleLogout">
        <el-icon>
          <MoonNight />
        </el-icon>
        <span>退出登录</span>
      </div>
    </div>

    <!-- 添加ProfileEditDialog组件 -->
    <ProfileEditDialog
      v-model:visible="showProfileDialog"
      @profile-updated="handleProfileUpdated"
      @update:visible="showProfileDialog = false"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ArrowLeft, Setting, Location, ShoppingBag, MoonNight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from '@/utils/request'
import { useRouter } from 'vue-router'
import ProfileEditDialog from './ProfileEditDialog.vue'

const router = useRouter()
const emit = defineEmits(['logout'])
const showProfileDialog = ref(false)

const checkProfileStatus = () => {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  if (!userInfo.profileCompleted) {
    showProfileDialog.value = true
  }
}

const handleProfileUpdated = (user) => {
  // 更新本地存储的用户信息
  localStorage.setItem('userInfo', JSON.stringify(user))
  showProfileDialog.value = false
  ElMessage.success('个人资料更新成功')
}

const handleLogout = async () => {
  try {
    // 发送登出请求到后端
    await axios.post('/auth/logout', {}, {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })
    emit('logout')
    // 清除本地存储的用户信息
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/shop')
  } catch (error) {
    console.error('登出失败:', error)
    ElMessage.error('退出登录失败，请重试')
  }
}
</script>

<style scoped>
.settings-menu {
  padding: 20px;
  height: 100%;
  background-color: white;
}

.back-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  margin-bottom: 20px;
  cursor: pointer;
  font-size: 14px;
  color: #333;
}

.menu-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.menu-item {
  display: flex;
  flex-direction: row;
  justify-content: flex-start;
  align-items: center;
  padding: 12px 8px;
  cursor: pointer;
  text-decoration: none;
  color: #333;
  gap: 12px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.menu-item:hover {
  background-color: rgba(16, 137, 16, 0.1);
  color: rgb(16, 137, 16);
}

.menu-item.active {
  background-color: rgba(16, 137, 16, 0.1);
  color: rgb(16, 137, 16);
}

.el-icon {
  font-size: 18px;
}
</style>