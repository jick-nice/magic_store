<template>
  <div class="settings-view">
    <el-container>
      <el-header style="padding: 0;">
        <HeaderView />
      </el-header>
      <el-container>
        <el-aside width="36vh" class="aside-scrollable">
          <SettingsMenu @logout="handleLogout" />
        </el-aside>
        <el-main class="main-scrollable">
          <div class="settings-container">
            <div class="settings-section">
              <div class="section-title">商家基本信息</div>
              <div class="setting-item">
                <div class="item-label">店铺名称</div>
                <div class="item-content">
                  <el-input v-model="businessInfo.storeName" placeholder="请输入店铺名称" />
                </div>
              </div>
              <div class="setting-item">
                <div class="item-label">联系人姓名</div>
                <div class="item-content">
                  <el-input v-model="businessInfo.contactName" placeholder="请输入联系人姓名" />
                </div>
              </div>
              <div class="setting-item">
                <div class="item-label">联系电话</div>
                <div class="item-content">
                  <el-input v-model="businessInfo.phone" placeholder="请输入联系电话" @blur="validatePhone" />
                </div>
              </div>
            </div>

            <div class="settings-section">
              <div class="section-title">店铺信息</div>
              <div class="setting-item">
                <div class="item-label">经营类目</div>
                <div class="item-content">
                  <el-select v-model="businessInfo.category" placeholder="请选择经营类目" style="width: 100%">
                    <el-option v-for="item in categories" :key="item.value" :label="item.label" :value="item.value" />
                  </el-select>
                </div>
              </div>
              <div class="setting-item">
                <div class="item-label">店铺地址</div>
                <div class="item-content address-input">
                  <el-input type="textarea" v-model="businessInfo.address" :rows="3" placeholder="请输入店铺详细地址" />
                  <el-icon size="20" style="color: rgb(16, 137, 16); cursor: pointer;" @click="getAddress">
                    <LocationFilled />
                  </el-icon>
                </div>
              </div>
              <div class="setting-item">
                <div class="item-label">营业执照</div>
                <div class="item-content">
                  <el-upload class="license-uploader" action="#" :auto-upload="false" :show-file-list="false"
                    :on-change="handleLicenseChange">
                    <el-image v-if="businessInfo.license" :src="businessInfo.license" fit="cover"
                      class="license-image" />
                    <div v-else class="upload-placeholder">
                      <el-icon :size="24">
                        <Plus />
                      </el-icon>
                      <span>上传营业执照</span>
                    </div>
                  </el-upload>
                  <div class="upload-tip">支持 jpg、png 格式，大小不超过 5MB</div>
                </div>
              </div>
            </div>

            <div class="submit-section">
              <div class="dialog-btn btn-success" :class="{ 'btn-disabled': !isValidForm }" @click="handleSubmit">
                提交申请
              </div>
            </div>
          </div>
        </el-main>
      </el-container>
    </el-container>
    <CustomLoading :visible="isLoading" text="正在获取当前位置..." textSize="18px" textColor="#5bb95b" iconSize="60px" />
  </div>
</template>

<script>
import HeaderView from '@/components/Header.vue'
import SettingsMenu from '@/components/SettingsMenu.vue'
import CustomLoading from '@/components/CustomLoading.vue'
import { ElMessage } from 'element-plus'
import { LocationFilled, Plus } from '@element-plus/icons-vue'
import axios from '@/utils/request'

export default {
  name: 'BusinessRegister',
  components: {
    HeaderView,
    SettingsMenu,
    CustomLoading,
    LocationFilled,
    Plus
  },
  data() {
    return {
      businessInfo: {
        storeName: '',
        contactName: '',
        phone: '',
        category: '',
        address: '',
        license: ''
      },
      categories: [
        { value: 'food', label: '餐饮美食' },
        { value: 'retail', label: '零售百货' },
        { value: 'service', label: '生活服务' },
        { value: 'education', label: '教育培训' },
        { value: 'other', label: '其他' }
      ],
      isLoading: false
    }
  },
  computed: {
    isValidForm() {
      return this.businessInfo.storeName &&
        this.businessInfo.contactName &&
        this.isValidPhone &&
        this.businessInfo.category &&
        this.businessInfo.address &&
        this.businessInfo.license
    },
    isValidPhone() {
      const phoneRegex = /^1[3-9]\d{9}$/
      return phoneRegex.test(this.businessInfo.phone)
    }
  },
  methods: {
    validatePhone() {
      if (this.businessInfo.phone && !this.isValidPhone) {
        ElMessage.warning('请输入正确的手机号码')
      }
    },
    async getAddress() {
      this.isLoading = true
      try {
        const position = await new Promise((resolve, reject) => {
          navigator.geolocation.getCurrentPosition(resolve, reject)
        })

        const { latitude, longitude } = position.coords
        const response = await axios.get(`https://api.map.baidu.com/reverse_geocoding/v3/?ak=YOUR_BAIDU_MAP_KEY&output=json&coordtype=wgs84ll&location=${latitude},${longitude}`)

        if (response.data.status === 0) {
          const result = response.data.result
          this.businessInfo.address = `${result.addressComponent.province}${result.addressComponent.city}${result.addressComponent.district}${result.addressComponent.street}${result.addressComponent.street_number}`
        } else {
          ElMessage.warning('获取位置信息失败')
        }
      } catch (error) {
        ElMessage.warning('获取位置信息失败')
      } finally {
        this.isLoading = false
      }
    },
    handleLicenseChange(file) {
      const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
      const isLt5M = file.size / 1024 / 1024 < 5

      if (!isImage) {
        ElMessage.error('营业执照只能是 jpg 或 png 格式!')
        return
      }
      if (!isLt5M) {
        ElMessage.error('营业执照大小不能超过 5MB!')
        return
      }

      // 将图片转换为base64
      const reader = new FileReader()
      reader.readAsDataURL(file.raw)
      reader.onload = () => {
        this.businessInfo.license = reader.result
      }
    },
    async handleSubmit() {
      if (!this.isValidForm) {
        ElMessage.warning('请填写完整的商家信息')
        return
      }

      try {
        const token = localStorage.getItem('token')
        await axios.post('http://localhost:8080/api/auth/business/register',
          this.businessInfo,
          { headers: { Authorization: `Bearer ${token}` } }
        )

        ElMessage.success('商家注册申请提交成功，请等待审核')
        this.$router.push('/shop')
      } catch (error) {
        ElMessage.error('商家注册申请提交失败')
      }
    },
    handleLogout() {
      localStorage.removeItem('token')
      this.$router.push('/shop')
    }
  }
}
</script>

<style scoped>
.settings-view {
  height: 100vh;
  background-color: #f5f7fa;
}

.aside-scrollable {
  height: calc(100vh - 60px);
  overflow-y: auto;
  background-color: white;
  border-right: 1px solid #e6e6e6;
}

.main-scrollable {
  height: calc(100vh - 60px);
  overflow-y: auto;
  padding: 20px;
}

.settings-container {
  max-width: 800px;
  margin: 0 auto;
}

.settings-section {
  background: white;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 20px;
}

.section-title {
  font-size: 18px;
  font-weight: 500;
  color: #333;
  margin-bottom: 20px;
  text-align: left;
}

.setting-item {
  margin-bottom: 20px;
  text-align: left;
}

.item-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.item-content {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.address-input {
  position: relative;
  width: 100%;
}

.address-input .el-icon {
  position: absolute;
  right: 10px;
  top: 10px;
}

.license-uploader {
  width: 200px;
}

.license-image {
  width: 200px;
  height: 200px;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
}

.upload-placeholder {
  width: 200px;
  height: 200px;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #8c939d;
  cursor: pointer;
}

.upload-placeholder:hover {
  border-color: rgb(16, 137, 16);
  color: rgb(16, 137, 16);
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.submit-section {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

.dialog-btn {
  padding: 9px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  min-width: 120px;
  text-align: center;
}

.btn-success {
  background-color: rgb(16, 137, 16);
  border: 1px solid rgb(16, 137, 16);
  color: #fff;
}

.btn-success:hover {
  background-color: rgb(14, 123, 14);
  border-color: rgb(14, 123, 14);
}

.btn-disabled {
  background-color: #c0c4cc;
  border-color: #c0c4cc;
  color: #fff;
  cursor: not-allowed;
}

:deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  transition: all 0.3s;
}

:deep(.el-input__wrapper.is-focus),
:deep(.el-input.is-focus .el-input__wrapper) {
  box-shadow: 0 0 0 1px rgb(16, 137, 16) inset !important;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px rgb(16, 137, 16) inset !important;
}

:deep(.el-textarea__inner) {
  box-shadow: 0 0 0 1px #dcdfe6 inset;
  transition: all 0.3s;
}

:deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 1px rgb(16, 137, 16) inset !important;
}

:deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 0 1px rgb(16, 137, 16) inset !important;
}
</style>
