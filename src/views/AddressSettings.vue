<template>
  <div class="settings-view">
    <el-container>
      <el-header style="padding: 0;">
        <HeaderView />
      </el-header>
      <el-container>
        <el-aside width="36vh" class="aside-scrollable">
          <SettingsMenu @upgrade="handleUpgrade" @create-family="handleCreateFamily"
            @manage-address="handleManageAddress" @payment="handlePayment" @rewards="handleRewards"
            @notifications="handleNotifications" @membership="handleMembership" @logout="handleLogout" />
        </el-aside>
        <el-main class="main-scrollable">
          <div class="settings-container">
            <LineView dir="column" jus="" ali="" gap="16px" padding="24px">
              <LineView dir="row" jus="space-between" ali="center">
                <TextView size="18px" color="rgb(52,53,56)" weight="bold">收货地址</TextView>
                <LineView dir="row" jus="" ali="center" gap="8px" class="add-address" @click="handleAddAddress">
                  <el-icon color="rgb(16, 137, 16)" :size="20">
                    <Plus />
                  </el-icon>
                  <TextView size="14px" color="rgb(16, 137, 16)" weight="500">新增收货地址</TextView>
                </LineView>
              </LineView>

              <LineView v-for="(address, index) in addressList" :key="index" dir="column" jus="" ali="" gap="8px"
                padding="16px" margin="0" back="white" borderR="8px" border="1px solid #e4e7ed">
                <LineView dir="row" jus="space-between" ali="center">
                  <LineView dir="row" jus="" ali="center" gap="12px">
                    <TextView size="15px" color="rgb(52,53,56)" weight="bold">{{ address.name }}</TextView>
                    <TextView size="14px" color="rgb(96,98,102)">{{ address.phone }}</TextView>
                    <TextView v-if="address.default" size="12px" color="rgb(16, 137, 16)" padding="0px 8px"
                      back="rgba(16, 137, 16, 0.1)" borderR="12px" border="solid 1px rgb(16, 137, 16)">默认
                    </TextView>
                  </LineView>
                  <LineView dir=" row" jus="" ali="center" gap="16px">
                    <TextView v-if="!address.default" class="action-btn" @click="handleSetDefault(index)" size="14px"
                      color="rgb(16, 137, 16)">设为默认</TextView>
                    <TextView class="action-btn" @click="handleDeleteAddress(index)" size="14px"
                      color="rgb(245,108,108)">删除</TextView>
                  </LineView>
                </LineView>
                <TextView size="14px" color="rgb(96,98,102)">{{ address.address }}</TextView>
              </LineView>
            </LineView>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <!-- 新增地址对话框 -->
    <el-dialog v-model="showAddressDialog" width="30%" center align-center :show-close="false">
      <el-icon class="close-btn" @click="closeDialog">
        <CloseBold />
      </el-icon>
      <div class="dialog-content">
        <LineView dir="column" jus="" ali="" gap="16px" margin="24px 0">
          <LineView dir="column" jus="" ali="" gap="8px">
            <TextView size="14px" color="rgb(52,53,56)" weight="500">收货人</TextView>
            <el-input v-model="newAddress.receiverName" placeholder="请输入收货人姓名" />
          </LineView>
          <LineView dir="column" jus="" ali="" gap="8px">
            <TextView size="14px" color="rgb(52,53,56)" weight="500">手机号码</TextView>
            <el-input v-model="newAddress.phoneNumber" placeholder="请输入手机号码" />
          </LineView>
          <LineView dir="column" jus="" ali="" gap="8px">
            <TextView size="14px" color="rgb(52,53,56)" weight="500">所在地区</TextView>
            <LineView dir="row" jus="" ali="center" gap="8px" style="width: 100%">
              <el-select v-model="newAddress.province" placeholder="选省份" style="width: 160px"
                @change="handleProvinceChange">
                <el-option v-for="item in provinces" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
              <el-select v-model="newAddress.city" placeholder="选城市" style="width: 160px; margin: 0 10px"
                @change="handleCityChange">
                <el-option v-for="item in cities" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
              <el-select v-model="newAddress.district" placeholder="选区县" style="width: 160px">
                <el-option v-for="item in districts" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </LineView>
          </LineView>
          <LineView dir="column" jus="" ali="" gap="8px">
            <TextView size="14px" color="rgb(52,53,56)" weight="500">详细地址</TextView>
            <el-input v-model="newAddress.detailAddress" type="textarea" :rows="3" placeholder="请输入详细地址"
              style="flex: 1" />

          </LineView>
          <el-checkbox v-model="newAddress.isDefaultAddress" style="margin-top: 8px;">
            <TextView size="14px" color="rgb(52,53,56)">设为默认收货地址</TextView>
          </el-checkbox>
        </LineView>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <div class="dialog-btn btn-default" @click="closeDialog">取消</div>
          <div class="dialog-btn btn-success" @click="handleSaveAddress">确认</div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import HeaderView from '@/components/Header.vue'
import SettingsMenu from '@/components/SettingsMenu.vue'
import { Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

export default {
  name: 'AddressSettings',
  components: {
    HeaderView,
    SettingsMenu,
    Plus
  },
  data() {
    return {
      addressList: [],
      showAddressDialog: false,
      newAddress: {
        receiverName: '',
        phoneNumber: '',
        province: '',
        city: '',
        district: '',
        detailAddress: '',
        isDefaultAddress: false
      },
      provinces: [], // 省份列表
      cities: [], // 城市列表
      districts: [], // 区县列表
      amapKey: 'e8b2537970ee1f499b183741d4b88898'
    }
  },
  computed: {
    isValidForm() {
      return this.newAddress.receiverName &&
        this.isValidPhone &&
        this.newAddress.province &&
        this.newAddress.city &&
        this.newAddress.district &&
        this.newAddress.detailAddress
    },
    isValidPhone() {
      const phoneRegex = /^1[3-9]\d{9}$/
      return phoneRegex.test(this.newAddress.phoneNumber)
    },
  },
  methods: {
    async fetchAddresses() {
      try {
        const response = await request.get('/address')
        this.addressList = response.map(address => ({
          id: address.id,
          name: address.receiverName,
          phone: address.phoneNumber,
          address: address.address,
          default: address.default
        }))
      } catch (error) {
        console.error('获取地址列表失败:', error)
        ElMessage.error(error.response || '获取地址列表失败')
      }
    },

    handleAddAddress() {
      this.showAddressDialog = true
      // 加载省份数据
      this.loadProvinces()
    },

    closeDialog() {
      this.showAddressDialog = false
      this.newAddress = {
        receiverName: '',
        phoneNumber: '',
        province: '',
        city: '',
        district: '',
        detailAddress: '',
        isDefaultAddress: false,
      }
      // 清空城市和区县数据
      this.cities = []
      this.districts = []
    },

    async handleSaveAddress() {
      if (!this.isValidForm) {
        ElMessage.error('请填写正确的地址信息');
        return;
      }

      try {
        const response = await request.post('/address', {
          receiverName: this.newAddress.receiverName,
          phoneNumber: this.newAddress.phoneNumber,
          province: this.provinces.find(p => p.value === this.newAddress.province)?.label,
          city: this.cities.find(c => c.value === this.newAddress.city)?.label,
          district: this.districts.find(d => d.value === this.newAddress.district)?.label,
          detailAddress: this.newAddress.detailAddress,
          isDefault: this.newAddress.isDefaultAddress,
          address: `${this.provinces.find(p => p.value === this.newAddress.province)?.label}${this.cities.find(c => c.value === this.newAddress.city)?.label}${this.districts.find(d => d.value === this.newAddress.district)?.label}${this.newAddress.detailAddress}`
        });

        if (response.code === 200) {
          ElMessage.success('添加地址成功');
          this.closeDialog();
          await this.fetchAddresses();
        } else {
          ElMessage.error(response.message || '添加地址失败');
        }
      } catch (error) {
        ElMessage.error(error.response?.message || '添加地址失败');
      }
    },

    async handleSetDefault(index) {
      try {
        const addressId = this.addressList[index].id
        await request.put(`/address/${addressId}/default`)
        ElMessage.success('设置默认地址成功')
        await this.fetchAddresses()
      } catch (error) {
        ElMessage.error(error.response || '设置默认地址失败')
      }
    },

    async handleDeleteAddress(index) {
      try {
        const addressId = this.addressList[index].id
        await request.delete(`/address/${addressId}`)
        ElMessage.success('删除地址成功')
        await this.fetchAddresses()
      } catch (error) {
        ElMessage.error(error.response || '删除地址失败')
      }
    },

    // 加载省份数据
    async loadProvinces() {
      try {
        const response = await request.get('/address/region/provinces')
        this.provinces = response.data.map(province => ({
          value: province.areaId,
          label: province.name,
          code: province.areaId
        }))
      } catch (error) {
        console.error('获取省份数据失败:', error)
        ElMessage.error('获取省份数据失败')
      }
    },

    // 加载城市数据
    async loadCities(provinceId) {
      try {
        const response = await request.get(`/address/region/cities/${provinceId}`)
        this.cities = response.data.map(city => ({
          value: city.areaId,
          label: city.name,
          code: city.areaId
        }))
        this.newAddress.city = ''
        this.newAddress.district = ''
        this.districts = []
      } catch (error) {
        console.error('获取城市数据失败:', error)
        ElMessage.error('获取城市数据失败')
      }
    },

    // 加载区县数据
    async loadDistricts(cityId) {
      try {
        const response = await request.get(`/address/region/districts/${cityId}`)
        this.districts = response.data.map(district => ({
          value: district.areaId,
          label: district.name,
          code: district.areaId
        }))
        this.newAddress.district = ''
      } catch (error) {
        console.error('获取区县数据失败:', error)
        ElMessage.error('获取区县数据失败')
      }
    },

    // 省份改变时触发
    handleProvinceChange(value) {
      if (value) {
        this.loadCities(value)
      } else {
        this.cities = []
        this.districts = []
        this.newAddress.city = ''
        this.newAddress.district = ''
      }
    },

    // 城市改变时触发
    handleCityChange(value) {
      if (value) {
        this.loadDistricts(value)
      } else {
        this.districts = []
        this.newAddress.district = ''
      }
    }
  },
  mounted() {
    this.fetchAddresses()
  }
}
</script>

<style scoped>
.settings-view {
  height: 100vh;
  background-color: #f5f7fa;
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

.aside-scrollable {
  height: calc(100vh - 60px);
  overflow-y: auto;
  background-color: white;
  border-right: 1px solid #e6e6e6;
}

.settings-section {
  background: white;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 20px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 20px;
  color: #333;
}

.add-address {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
  color: rgb(16, 137, 16);
  margin-bottom: 20px;
}

.add-address:hover {
  background-color: rgba(16, 137, 16, 0.1);
}

.address-item {
  border: 1px solid #e6e6e6;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
}

.close-btn {
  width: 100%;
  display: flex;
  flex: 1;
  flex-direction: row;
  align-items: center;
  justify-content: flex-end;
}

.address-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.recipient {
  font-weight: 600;
}

.phone {
  color: #666;
}

.address-detail {
  color: #666;
  line-height: 1.5;
  margin-bottom: 12px;
}

.address-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  border-top: 1px solid #e6e6e6;
  padding-top: 12px;
}

.action-btn {
  cursor: pointer;
  color: #666;
  transition: color 0.3s ease;
}

.action-btn:hover {
  color: rgb(16, 137, 16);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px;
}

.dialog-btn {
  padding: 9px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-default {
  background-color: #f5f7fa;
  border: 1px solid #dcdfe6;
  color: #606266;
}

.btn-default:hover {
  color: rgb(16, 137, 16);
  border-color: #c2e7c2;
  background-color: #f0f9f0;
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

:deep(.el-dialog) {
  border-radius: 8px;
}

:deep(.el-input__wrapper),
:deep(.el-textarea__inner) {
  background-color: #f5f7fa;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: rgb(16, 137, 16);
  border-color: rgb(16, 137, 16);
}

:deep(.el-checkbox__input.is-focus .el-checkbox__inner),
:deep(.el-checkbox__inner:hover) {
  border-color: rgb(16, 137, 16);
}
</style>