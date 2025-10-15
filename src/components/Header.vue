<template>
  <div class="header">
    <div class="header_box">
      <el-row class="header_row" :gutter="10">

        <el-col v-if="$route.path !== '/search-results'" class="header_operation" :span="1"
          @click="fetchMembershipInfo">
          <el-image style="height: 18px; width: 18px;" :src="Operation" />
        </el-col>

        <el-col v-else :span="1" class="back-button" @click="this.$router.push('/shop')">
          <el-icon class="back-button-icon" :size="18">
            <Back />
          </el-icon>
        </el-col>

        <el-drawer size="18%" v-model="showOperation" direction="ltr" :with-header="false">
          <el-col style="width: 100%;" align="start">
            <el-col style="width: 100%;border-bottom:solid 1px rgb(222, 221, 221);padding-bottom:10px;" align="start">
              <el-text truncated tag="b" style="font-size: 17px;width: 100%;color:rgb(52,53,56);font-family:'A'">{{
                memberInfo?.email || 'Magic Store' }}</el-text>
              <el-text v-if="memberInfo.registerDate !== ''"
                style="font-size: 10px;width: 100%;color:rgb(52,53,56);font-family:'A';margin-top:12px;">
                自{{ memberInfo.registerDate }}成为Magic Store客户距今已经{{ memberInfo.memberDays }}天了！
              </el-text>
              <el-text v-else style="font-size: 10px;width: 100%;color:rgb(52,53,56);font-family:'A';margin-top:12px;">
                快登录Magic Store吧！
              </el-text>
            </el-col>
            <div class="drawer_part">
              <el-row class="drawer_part_line" align="middle" @click="toAccountSettings">
                <el-image class="drawer_img" :src="accont" />
                <el-text size="large" style="color: rgb(0,0,8);">账户设置</el-text>
              </el-row>
              <el-row class="drawer_part_line" align="middle" @click="toAddressSettings">
                <el-image class="drawer_img" :src="deliver" />
                <el-text size="large" style="color: rgb(0,0,8);">地址管理</el-text>
              </el-row>
              <el-row class="drawer_part_line" align="middle" @click="toBusinessRegister">
                <el-image class="drawer_img" :src="store" />
                <el-text size="large" style="color: rgb(0,0,8);">商家注册</el-text>
              </el-row>
              <el-row class="drawer_part_line" align="middle" @click="handleLogout">
                <el-image class="drawer_img" :src="log_out" />
                <el-text size="large" style="color: rgb(0,0,8);">登出</el-text>
              </el-row>
            </div>
          </el-col>
        </el-drawer>
        <el-col :span="4" align="start">
          <el-image style="height: 50px; width: 100px;" :src="logo" />
        </el-col>
        <el-col :span="9">
          <div class="header_search">
            <el-popover v-model="showSearchSuggestions" placement="bottom-start" :width="400" trigger="click"
              popper-class="search-popover">
              <template #reference>
                <div class="search-input-container">
                  <input class="search_input" v-model="searchInput" placeholder="搜索 商品，闲置"
                    @focus="showSearchSuggestions = true" @keyup.enter="handleSearch" />
                  <el-icon color="#313235" :size="20" @click="handleSearch">
                    <Search />
                  </el-icon>
                </div>
              </template>

              <!-- 搜索建议内容 -->
              <div class="search-suggestions">
                <div class="hot-searches">
                  <h4>热门搜索</h4>
                  <div class="search-tags">
                    <span v-for="tag in hotSearches" :key="tag.text" class="search-tag" @click="handleTagClick(tag)">
                      {{ tag.text }}
                    </span>
                  </div>
                </div>
              </div>
            </el-popover>
          </div>
        </el-col>
        <el-col align="end" :span="10">
          <el-row align="middle" justify="center" :gutter="10">
            <template v-if="!userInfo">
              <el-col :span="24">
                <LineView dir="row" jus="flex-end" ali="center" gap="12px" flex="1">
                  <TextView size="18px" bgColor="#108910" color="white" weight="bold" borderR="24px" lspace="2px"
                    padding="10px 28px" title="" @click="showLoginDialog = true">
                    登录</TextView>
                  <TextView size="18px" bgColor="white" color="#108910" weight="bold" borderR="24px" lspace="2px"
                    padding="10px 28px" border="solid 1px #108910" @click="showSignupDialog = true">
                    注册</TextView>
                </LineView>
              </el-col>
            </template>
            <template v-else>
              <el-col :span="7">
                <LineView dir="row" jus="" ali="center" gap="8px" margin="0 0 0 12px">
                  <el-icon color="#313235" :size="20">
                    <Phone />
                  </el-icon>
                  <TextView size="" color="" family="A" weight="">{{
                    defaultAddress?.phone || '未设置手机号' }}</TextView>
                </LineView>
              </el-col>
              <el-col :span="13">
                <LineView dir="row" jus="" ali="center" gap="8px">
                  <el-icon color="#313235" :size="20">
                    <Van />
                  </el-icon>
                  <TextView size="" color="" family="A" weight="" width="100%"
                    :title="defaultAddress?.address || '未设置收货地址'">
                    {{ defaultAddress?.address || '未设置收货地址' }}
                  </TextView>
                </LineView>
              </el-col>
              <el-col :span="4">
                <el-row align="middle" justify="end" :gutter="8">
                  <div class="header_cart" @click="showCart = true">
                    <el-icon color=" #313235" :size="20">
                      <ShoppingCart />
                    </el-icon>
                  </div>
                </el-row>
              </el-col>
            </template>
          </el-row>
        </el-col>
      </el-row>
      <CustomLoading :visible="isLoading" text="正在获取当前位置..." textSize="18px" textColor="#5bb95b" iconSize="60px" />
    </div>
    <el-drawer class="cart_drawer" size="30%" v-model="showCart" direction="rtl" :with-header="false">
      <el-col>
        <el-row align="middle" justify="space-between"
          style="border-bottom: solid 1px rgb(222, 221, 221);padding-bottom: 4px;">
          <el-icon class="drawer_img_hover" @click="showCart = false">
            <CloseBold />
          </el-icon>
          <el-text>
            我的购物车
          </el-text>
          <!-- 添加地址 -->
          <el-image class="drawer_img drawer_img_hover" :src="address" @click="fetchAddressList" />
          <!-- 地址Drawer -------------------------------------------------------------------------------------------->
          <el-dialog class="address_dialog" v-model="showAddress" width="30%" lock-scroll :show-close="false">
            <template #header="{ titleId, titleClass }">
              <LineView style="border-bottom: solid 1px rgb(222, 221, 221);padding-bottom:4px;" :class="titleClass"
                :id="titleId" dir="row" ali="center" jus="space-between">
                <el-text>
                  地址管理
                </el-text>
                <el-icon v-if="showChange == false" class="drawer_img_hover" @click="showAddress = false">
                  <CloseBold />
                </el-icon>
                <el-icon v-else class="drawer_img_hover" @click="showChange = false">
                  <Back />
                </el-icon>
              </LineView>
            </template>
            <el-scrollbar height="60vh" v-if="!showChange"
              style="background-color: rgba(168,169,169,0.2);border-radius: 4px;">
              <LineView dir="column" jus="" ali="" gap="8px" padding="8px 8px 40px 8px" flex="1">
                <el-radio-group v-model="radio" style="width:100%;gap:8px;" fill="#108910" text-color="#108910">
                  <LineView back="white" dir="column" jus="" flex="1" padding="6px 10px" borderR="8px" width="100%"
                    v-for="(address, index) in addressList" :key="address.id">
                    <TextView size="13px" color="rgba(0,0,0,0.5)" weight="" height="30px" width="100%"
                      :title="address.address">{{
                        address.address }}
                    </TextView>
                    <LineView style="border-bottom:1px solid rgba(222, 221, 221,0.4);" dir="row" jus="" ali="baseline"
                      gap="8px" flex="1" width="100%" padding="0 0 8px 0">
                      <TextView size="11px" color="rgba(0,0,0,0.8)" weight="">{{ address.receiverName }}</TextView>
                      <TextView size="11px" color="rgba(0,0,0,0.5)" weight="">{{ address.phoneNumber }}</TextView>
                    </LineView>
                    <LineView dir="row" jus="space-between" ali="center" gap="" flex="1" width="100%"
                      padding="4px 0 0 0">
                      <LineView dir="row" jus="" ali="center" gap="8px">
                        <el-radio class="custom-radio"
                          style="height:auto;margin:4px 0;border-color: #108910; color: #108910;" :value="index"
                          @change="setDefaultAddress(address.id)"></el-radio>
                        <TextView size="12px" color="" weight="">默认/选择</TextView>
                      </LineView>
                      <LineView dir="row" jus="space-between" ali="center" gap="10px">
                        <TextView class="address_btn" size="12px" padding="0 8px" @click="deleteAddress(address.id)">删除
                        </TextView>
                        <TextView class="address_btn" size="12px" padding="0 8px" @click="copyAddress(address)">复制
                        </TextView>
                        <TextView @click="handleEditAddress(address)" class="address_btn" size="12px" padding="0 8px">修改
                        </TextView>
                      </LineView>
                    </LineView>
                  </LineView>
                </el-radio-group>
              </LineView>
              <LineView class="cart_pay" v-if="showChange == false" back="rgb(16, 137, 16)" dir="row" jus="center"
                ali="center" borderR="24px" width="100%" flex="1" padding="8px 0" @click="handleAddAddress">
                <TextView size="" color="white" weight="">添加地址</TextView>
              </LineView>
            </el-scrollbar>
            <!-- 添加和修改地址 -->
            <LineView v-if="showChange" dir="column" jus="" ali="" gap="4px" back="white" flex="1"
              padding="8px 8px 80px 8px" borderR="4px">
              <el-Image style="flex:1;height:80px;border-radius:4px;" :src="require('./images/addAddress.png')"
                alt='' />
              <LineView dir="column" jus="" ali="" gap="" border="solid 1px rgba(0,0,0,0.5)" padding="2px 12px 4px 4px"
                margin="8px 0 0 0" borderR="4px">
                <TextView size="10px" color="" weight="">收货人</TextView>
                <input type="text" :maxlength="10" class="address_input" v-model="addressInfo.name">
              </LineView>
              <LineView dir="column" jus="" ali="" gap="" border="solid 1px rgba(0,0,0,0.5)" padding="2px 12px 4px 4px"
                margin="8px 0 0 0" borderR="4px">
                <TextView size="10px" color="" weight="">手机号</TextView>
                <input :maxlength="11" class="address_input" v-model="addressInfo.phone" @input="validatePhone"
                  @blur="validatePhoneOnBlur">
              </LineView>
              <LineView dir="column" jus="" ali="" gap="" border="solid 1px rgba(0,0,0,0.5)" padding="2px 12px 4px 4px"
                margin="8px 0 0 0" borderR="4px">
                <TextView size="10px" color="" weight="">收货地址</TextView>
                <LineView dir="row" jus="" ali="center" gap="" flex="1">
                  <input style="flex:1;" :maxlength="30" type="text" class="address_input"
                    v-model="addressInfo.position" />
                  <el-icon size="20" style="color: #108910;" @click="getAddress">
                    <LocationFilled />
                  </el-icon>
                </LineView>
              </LineView>
              <LineView class="cart_pay" back="rgb(16, 137, 16)" dir="row" jus="center" ali="center" borderR="24px"
                width="90%" flex="1" padding="8px 0" margin="0 0 20px 0" @click="handleSaveAddress">
                <TextView size="" color="white" weight="">保存地址</TextView>
              </LineView>
            </LineView>
          </el-dialog>
          <!-- 地址Drawer结束-------------------------------------------------------------------------------------- -->
        </el-row>
        <div class="cart_drawer_content1" v-if="defaultAddress">
          <el-image class="cart_drawer_content1_icon"
            :src="defaultAddress.avatar || require('./images/default-avatar.png')" />
          <LineView dir="column" jus="" ali="" gap="" height="" width="60%" flex="1">
            <TextView size="12px" color="" weight="200" family="" lspace="" width="100%"
              :title="defaultAddress.address">
              {{ defaultAddress.address }}
            </TextView>
            <LineView dir="row" jus="" ali="center" gap="8px" height="" width="" margin="" padding="">
              <TextView size="11px" color="rgba(0,0,0,0.5)" weight="" family="" lspace="" margin="" padding=""
                :title="defaultAddress.name">{{ defaultAddress.name }}
              </TextView>
              <TextView size="11px" color="rgba(0,0,0,0.5)" weight="" family="" lspace="" margin="" padding="" title="">
                {{ defaultAddress.phone }}
              </TextView>
            </LineView>
            <LineView dir="row" jus="" ali="center" gap="" height="" width="" margin="" padding="">
              <el-Image style="width: 15px;height: 15px;" :src='dui' alt='' />
              <TextView size="10px" color="rgb(0,108,193)" weight="" family="" margin="" padding="">100%满意保证
              </TextView>
            </LineView>
          </LineView>
          <LineView dir="row" jus="flex-end" ali="" gap="" height="" width="" margin="" padding="">
            <TextView size="16px" color="#248067" weight="bold" family="A" margin="" padding="" title="">￥{{
              cartTotal.toFixed(2) }}
            </TextView>
          </LineView>
        </div>
        <div class=" cart_drawer_content" v-if="cartItems.length == 0">
          <el-image
            src="https://d2guulkeunn7d8.cloudfront.net/assets/rspack/EmptyStateGeneric-6a8317a7e980fbbc-v2.svg" />
          <TextView style="margin-top:8px" size="" color="rgb(99,104,113)" weight="" family="A">您的购物车什么都没有</TextView>
          <el-text class="go_shop" @click="showCart = false" size="large"
            style="color: rgb(40,153,40);margin-top:8px">去购物</el-text>
        </div>
        <el-scrollbar v-if="cartItems.length !== 0" height="73vh" style="padding-bottom: 32px;">
          <LineView style="border-bottom: solid 1px rgba(222, 221, 221,0.3);" dir="row" v-for="item in cartItems"
            :key="item.id" jus="space-between" ali="center" gap="8px" height="" width="" margin="" padding="8px 0">
            <el-image class="cart_drawer_content1_img" :src="item.image" />
            <LineView dir="column" jus="" ali="flex-start" gap="8px" flex="1">
              <LineView dir="row" jus="space-between" ali="center" gap="4px" flex="1" width="100%">
                <LineView>
                  <TextView size="14px" color="#248067" weight="bold" family="A" margin="" padding="" title="">
                    {{ item.name }}
                  </TextView>
                  <TextView v-if="item.productType !== 'SECOND_HAND'" size="12px" color="rgb(73,78,92)" weight="bold"
                    family="A" margin="2px 0 0 4px">
                    x {{ item.quantity }}
                  </TextView>
                </LineView>
                <!-- <LineView>
                  <TextView v-if="item.productType === 'SECOND_HAND'" style="border:solid 1px #141e1b" size="12px"
                    color="#141e1b" weight="bold" padding="2px 8px" borderR="24px">
                    <TextView color="#986524" size="12px" weight="bold">
                      闲置
                    </TextView>
                    商品
                  </TextView>
                  <TextView v-else style="border:solid 1px #141e1b" size="12px" color="#141e1b" weight="bold"
                    padding="2px 8px" borderR="24px">
                    <TextView color="#619ac3" size="12px" weight="bold">
                      商城
                    </TextView>
                    商品
                  </TextView>
                </LineView> -->
              </LineView>
              <LineView dir="row" jus="space-between" ali="center" gap="14px">
                <LineView v-if="item.productType !== 'SECOND_HAND'" dir="row" jus="" ali="center" gap="8px">
                  <el-icon size="14px" style="color:#1a6840;cursor:pointer;" @click="decreaseQuantity(item)">
                    <RemoveFilled />
                  </el-icon>
                  <TextView size="12px" color="rgb(73,78,92)" weight="bold" family="" margin="" padding="" title="">
                    {{ item.quantity }}
                  </TextView>
                  <el-icon size="14px" style="color:#1a6840;cursor:pointer;" @click="increaseQuantity(item)">
                    <CirclePlusFilled />
                  </el-icon>
                </LineView>
                <LineView style="border:solid 1px rgba(0,0,0,0.6);border-radius:12px;" dir="row" jus="" ali="center"
                  gap="4px" height="" width="" margin="" padding="2px 6px" @click="removeFromCart(item.id)">
                  <el-icon size="10px" style="color:rgb(77,83,95);">
                    <DeleteFilled />
                  </el-icon>
                  <TextView color="rgb(77,83,95)" size="8px" weight="bold">
                    删除
                  </TextView>
                </LineView>
              </LineView>
            </LineView>
            <LineView dir="column" jus="" ali="center" gap="4px" height="" width="" margin="" padding="">
              <TextView size="14px" color="" weight="bold" family="A" margin="" padding="" title="">
                {{ '￥' }}{{ item.price }}
              </TextView>
            </LineView>
          </LineView>
        </el-scrollbar>
      </el-col>
      <LineView v-if="cartItems.length > 0" class="cart_pay" dir="row" jus="space-between" ali="center" width="54vh"
        height="40px" margin="0 8px 8px 8px" padding="4px 18px" back="rgb(16, 137, 16)" borderR="24px"
        @click="handlePayment">
        <TextView size="14px" color="white" weight="bold">立即支付</TextView>
        <TextView size="14px" color="white" weight="bold" family="A">￥{{ cartTotal.toFixed(2) }}</TextView>
      </LineView>
    </el-drawer>
    <!-- 登录和注册对话框 -->
    <LoginView :visible="showLoginDialog" @close="showLoginDialog = false" @login-success="handleLoginSuccess"
      @switch-to-signup="switchToSignup" />
    <SignupView :visible="showSignupDialog" @close="showSignupDialog = false" @signup-success="handleSignupSuccess"
      @switch-to-login="switchToLogin" />
  </div>
</template>

<script>
import logo from './images/magic_store.png'
import Operation from './images/Operation.png'
import accont from './images/accont.png'
import deliver from './images/deliver.png'
import store from './images/store.png'
import log_out from './images/log-out.png'
import address from './images/address.png'
import addressBg from './images/addAddress.png'
import dui from './images/100%.png'
import { Search, Van, ShoppingCart, Phone, CloseBold, Back, LocationFilled, CirclePlusFilled, RemoveFilled, } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import LoginView from './LoginView.vue'
import SignupView from './SignupView.vue'
import CustomLoading from '@/components/CustomLoading.vue'
import request from '@/utils/request'
export default {
  name: 'HeaderView',
  components: {
    Search,
    Phone,
    Van,
    ShoppingCart,
    CustomLoading,
    CirclePlusFilled,
    RemoveFilled,
    LoginView,
    SignupView,
    CloseBold,
    Back,
    LocationFilled,
  },
  data() {
    return {
      logo,
      Operation,
      accont,
      dui,
      store,
      deliver,
      log_out,
      address,
      addressBg,
      showOperation: false,
      showCart: false,
      cart_info: false,
      showAddress: false,
      radio: null,
      showChange: false,
      addressList: [], // 地址列表
      addressInfo: {
        name: '',
        phone: '',
        position: '',
        id: null
      },
      isEdit: false,
      isLoading: false,
      searchInput: '',
      showSearchSuggestions: false,
      showLoginDialog: false,
      showSignupDialog: false,
      userInfo: null,
      cartItems: [],  // 购物车商品列表
      cartVisible: false,  // 购物车对话框是否可见
      defaultAddress: {},
      cartTotal: 0,
      memberInfo: {
        email: '',
        registerDate: '',
        memberDays: 0
      },
      hotSearches: [
        { text: '炸鸡套餐', type: 'NORMAL' },
        { text: '新鲜草莓', type: 'NORMAL' },
        { text: '英语', type: 'SECOND_HAND' },
        { text: '考研', type: 'SECOND_HAND' },
        { text: '可乐', type: 'NORMAL' },
        { text: '烤鸭', type: 'NORMAL' },
        { text: '面包', type: 'NORMAL' },
        { text: '巧克力', type: 'NORMAL' }
      ],
      hasSecondHandItems: false,
    }
  },
  methods: {
    // 增加商品数量
    async increaseQuantity(item) {
      try {
        const newQuantity = item.quantity + 1;
        await this.updateCartItemQuantity(
          item.productId,
          newQuantity,
          item.productType
        );
      } catch (error) {
        ElMessage.error('增加数量失败');
      }
    },

    // 减少商品数量
    async decreaseQuantity(item) {
      try {
        if (item.quantity <= 1) {
          // 当数量为1时，直接调用删除方法
          await this.removeFromCart(item.id);
        } else {
          const newQuantity = item.quantity - 1;
          await this.updateCartItemQuantity(
            item.productId,
            newQuantity,
            item.productType
          );
        }
      } catch (error) {
        ElMessage.error('操作失败');
      }
    },
    // 获取会员信息
    async fetchMembershipInfo() {
      try {
        const response = await request.get('/user/membership-info');
        if (response.data) {
          this.memberInfo = response.data;
        }
        this.showOperation = true;
      } catch (error) {
        this.showOperation = true;
        console.error('获取会员信息失败:', error);
      }
    },
    // 获取默认地址
    async fetchDefaultAddress() {
      try {
        const response = await request.get('/address/default')
        if (response) {
          this.defaultAddress = {
            name: response.receiverName,
            phone: response.phoneNumber,
            address: response.address,
            province: response.province,
            city: response.city,
            district: response.district,
            detailAddress: response.detailAddress,
            avatar: response.user.avatar
          }
        }
      } catch (error) {
        console.error('获取默认地址失败:', error)
      }
    },
    // 获取地址列表
    async fetchAddressList() {
      if (!this.showAddress) {
        this.showAddress = true
      }
      try {
        const response = await request.get('/address')
        this.addressList = response
        this.radio = this.addressList?.findIndex(item => item.default === true);
      } catch (error) {
        console.error('获取地址列表失败:', error)
        ElMessage.error('获取地址列表失败')
      }
    },
    //地址
    async addAddress() {
      // 获取完整地址字符串
      const fullAddress = this.addressInfo.position;
      const addressParts = fullAddress.split(/省|市|区/);
      const province = addressParts[0] || '';
      const city = addressParts[1] ? addressParts[1] + '市' : ''; //市后缀
      const district = addressParts[2] ? addressParts[2] + '区' : ''; //区后缀
      const detailAddress = addressParts.slice(3).join(''); // 剩余部分为详细地址

      // 进一步验证省、市、区是否为空
      if (!province || !city || !district) {
        ElMessage.error('地址信息不完整，请确保包含省、市、区');
        return;
      }

      const response = await request.post('/address', {
        receiverName: this.addressInfo.name,
        phoneNumber: this.addressInfo.phone,
        province: province,
        city: city,
        district: district,
        detailAddress: detailAddress,
        isDefault: this.addressInfo.default,
        address: fullAddress
      });

      if (response.code === 200) {
        ElMessage.success('添加地址成功');
        this.showChange = false;
        await this.fetchAddressList();
      } else {
        ElMessage.success('添加地址失败');
      }
    },
    // 修改地址
    async updateAddress() {
      try {
        const fullAddress = this.addressInfo.position;
        const addressParts = fullAddress.split(/省|市|区/);
        const province = addressParts[0] || '';
        const city = addressParts[1] ? addressParts[1] + '市' : '';
        const district = addressParts[2] ? addressParts[2] + '区' : '';
        const detailAddress = addressParts.slice(3).join('');

        if (!province || !city || !district) {
          ElMessage.error('地址信息不完整，请确保包含省、市、区');
          return;
        }

        const response = await request.put(`/address/${this.addressInfo.id}`, {
          receiverName: this.addressInfo.name,
          phoneNumber: this.addressInfo.phone,
          province: province,
          city: city,
          district: district,
          detailAddress: detailAddress,
          address: fullAddress,
          isDefault: this.addressInfo.default // 保持与后端一致
        });

        if (response.code === 200) {
          ElMessage.success('修改地址成功');
          this.showChange = false;
          await this.fetchAddressList();
          await this.fetchDefaultAddress();
        } else {
          ElMessage.error('修改地址失败');
        }
      } catch (error) {
        console.error('修改地址失败:', error);
        ElMessage.error('修改地址失败');
      }
    },

    // 复制地址
    copyAddress(address) {
      const addressText = `${address.receiverName} ${address.phoneNumber} ${address.address}`
      navigator.clipboard.writeText(addressText).then(() => {
        ElMessage.success('地址已复制到剪贴板')
      }).catch(() => {
        ElMessage.error('复制失败，请手动复制')
      })
    },
    // 删除地址
    async deleteAddress(id) {
      try {
        await request.delete(`/address/${id}`)
        ElMessage.success('删除地址成功')
        this.fetchAddressList()
        this.fetchDefaultAddress()
      } catch (error) {
        console.error('删除地址失败:', error)
        ElMessage.error('删除地址失败')
      }
    },

    // 设为默认地址
    async setDefaultAddress(id) {
      try {
        await request.put(`/address/${id}/default`)
        ElMessage.success('设置默认地址成功')
        this.fetchAddressList()
        this.fetchDefaultAddress()
      } catch (error) {
        console.error('设置默认地址失败:', error)
        ElMessage.error('设置默认地址失败')
      }
    },

    // 编辑地址
    handleEditAddress(address) {
      this.addressInfo = {
        id: address.id,
        name: address.receiverName,
        phone: address.phoneNumber,
        position: address.address,
        default: address.default
      }
      this.isEdit = true
      this.showChange = true
    },

    //新地址
    handleAddAddress() {
      this.addressInfo = {
        name: '',
        phone: '',
        position: '',
        id: null
      }
      this.isEdit = false
      this.showChange = true
    },

    // 保存地址（新增或修改）
    handleSaveAddress() {
      const fullAddress = this.addressInfo.position;
      const addressParts = fullAddress.split(/省|市|区/); // 根据省、市、区进行分割
      // 检查地址信息是否包含省、市、区
      const phoneRegex = /^1[3-9]\d{9}$/
      const isValidPhone = phoneRegex.test(this.addressInfo.phone)
      if (addressParts.length < 3) {
        ElMessage.error('地址信息不完整，请确保包含省、市、区');
        return;
      } else if (!this.addressInfo.name || !isValidPhone || !this.addressInfo.position) {
        ElMessage.warning('请填写正确信息')
        return
      }
      if (this.isEdit) {
        this.updateAddress()
      } else {
        this.addAddress()
      }

    },

    // 验证手机号
    validatePhone() {
      this.addressInfo.phone = this.addressInfo.phone.replace(/[^\d]/g, '')
    },

    validatePhoneOnBlur() {
      if (this.addressInfo.phone && !/^1[3-9]\d{9}$/.test(this.addressInfo.phone)) {
        ElMessage.warning('请输入正确的手机号')
        this.addressInfo.phone = ''
      }
    },

    // 获取当前位置
    async getAddress() {
      this.isLoading = true;
      try {
        const key = 'f953e53708422a164dbcda5f794db418';

        // 国内优先的多API获取IP方案
        let ip = null;
        const apiUrls = [
          { url: 'https://ip.useragentinfo.com/json', type: 'fetch' },
          { url: 'https://www.taobao.com/help/getip.php', type: 'fetch' },
          { url: 'https://cloudflare.com/cdn-cgi/trace', type: 'text' }  
        ];

        // 尝试依次获取IP
        for (const api of apiUrls) {
          try {
            if (api.type === 'jsonp') {
              // 处理JSONP类型接口
              const data = await this.fetchJsonp(api.url);
              if (data && data.ip) {
                ip = data.ip;
                console.log('获取IP成功(PC在线):', ip);
                break;
              }
            } else if (api.type === 'fetch') {
              // 处理标准JSON接口
              const response = await fetch(api.url, { timeout: 5000 });
              const data = await response.json();
              if (data && (data.ip || data.clientIP)) {
                ip = data.ip || data.clientIP;
                console.log(`获取IP成功(${api.url}):`, ip);
                break;
              }
            } else if (api.type === 'text') {
              // 处理Cloudflare文本类型
              const response = await fetch(api.url);
              const text = await response.text();
              const ipLine = text.split('\n').find(line => line.startsWith('ip='));
              if (ipLine) {
                ip = ipLine.split('=')[1];
                console.log('获取IP成功(Cloudflare):', ip);
                break;
              }
            }
          } catch (err) {
            console.error(`API ${api.url} 获取失败:`, err);
            // 继续尝试下一个API
          }
        }

        if (!ip) {
          throw new Error('获取IP地址失败');
        }

        console.log('当前IP地址:', ip);

        // 使用获取到的 IP 调用高德地图 API
        const ipLocationResponse = await fetch(`https://restapi.amap.com/v3/ip?key=${key}&ip=${ip}&output=json`, {
          headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json;charset=UTF-8'
          }
        });

        const locationData = await ipLocationResponse.json();
        console.log('IP定位返回数据:', locationData);

        if (locationData.status !== '1') {
          throw new Error('IP定位失败');
        }

        // 获取位置坐标
        let location = '';
        if (locationData.rectangle && typeof locationData.rectangle === 'string') {
          location = locationData.rectangle.split(';')[0];
        } else if (locationData.location) {
          location = locationData.location;
        } else {
          throw new Error('无法获取位置坐标');
        }

        // 使用逆地理编码获取详细地址
        const regeoResponse = await fetch(
          `https://restapi.amap.com/v3/geocode/regeo?key=${key}&location=${location}&extensions=all&output=json`, {
          headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json;charset=UTF-8'
          }
        });

        const regeoData = await regeoResponse.json();
        console.log('逆地理编码返回数据:', regeoData);

        if (regeoData.status !== '1' || !regeoData.regeocode || !regeoData.regeocode.addressComponent) {
          throw new Error('获取详细地址失败');
        }

        // 构建详细地址
        const addressComponent = regeoData.regeocode.addressComponent;
        const formattedAddress = regeoData.regeocode.formatted_address;

        let detailedAddress = '';

        // 添加省份
        if (addressComponent.province) {
          detailedAddress += addressComponent.province;
        }

        // 添加城市（处理直辖市）
        if (addressComponent.city && addressComponent.city.length > 0) {
          const isDirectCity = ['北京市', '上海市', '天津市', '重庆市'].includes(addressComponent.province);
          if (!isDirectCity) {
            detailedAddress += addressComponent.city;
          }
        }

        // 添加区县
        if (addressComponent.district) {
          detailedAddress += addressComponent.district;
        }

        // 添加街道和详细地址
        if (formattedAddress) {
          const streetInfo = formattedAddress.replace(detailedAddress, '').trim();
          if (streetInfo) {
            detailedAddress += streetInfo;
          }
        }

        if (!detailedAddress) {
          throw new Error('无法获取有效的地址信息');
        }

        this.addressInfo.position = detailedAddress;
        ElMessage.success('已获取详细地址');
      } catch (error) {
        console.error('获取位置详细错误:', error);
        ElMessage.error(error.message || '自动获取地址失败，请稍后重试');
        this.addressInfo.position = '';
      } finally {
        this.isLoading = false;
      }
    },

    // 用于处理JSONP请求的辅助方法
    fetchJsonp(url) {
      return new Promise((resolve, reject) => {
        const callbackName = 'jsonp_' + Date.now();
        window[callbackName] = (data) => {
          resolve(data);
          document.body.removeChild(script);
          delete window[callbackName];
        };

        const script = document.createElement('script');
        script.src = `${url}&callback=${callbackName}`;
        script.onerror = reject;
        document.body.appendChild(script);

        // 5秒超时处理
        setTimeout(() => {
          if (window[callbackName]) {
            delete window[callbackName];
            document.body.removeChild(script);
            reject(new Error('JSONP请求超时'));
          }
        }, 5000);
      });
    },
    toAccountSettings() {
      this.$router.push('/account');
      this.showOperation = false;
    },
    toAddressSettings() {
      this.$router.push('/address');
      this.showOperation = false;
    },
    toBusinessRegister() {
      this.$router.push('/business-register');
      this.showOperation = false;
    },
    handleLogout() {
      const userInfo = JSON.parse(localStorage.getItem('userInfo'));
      if (!userInfo) return;
      ElMessage.success('已退出登录');
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      localStorage.removeItem('userInfo');
      this.$router.go(0)
      this.showOperation = false;
    },
    handleLoginSuccess(userInfo) {
      this.userInfo = userInfo;
      this.showLoginDialog = false;
      this.fetchDefaultAddress() // 登录成功后获取默认地址
      this.$router.go(0)
    },
    switchToSignup() {
      this.showLoginDialog = false
      this.showSignupDialog = true
    },
    switchToLogin() {
      this.showSignupDialog = false
      this.showLoginDialog = true
    },
    handleSignupSuccess(userInfo) {
      this.userInfo = userInfo;
      this.showSignupDialog = false;
      this.fetchDefaultAddress() // 注册成功后获取默认地址
    },

    // 获取购物车商品
    async fetchCartItems() {
      try {
        const response = await request.get('/cart/items')
        if (response.data) {
          const itemMap = new Map()
          response.data.forEach(item => {
            const key = `${item.productId}-${item.productType}`
            if (!itemMap.has(key)) {
              itemMap.set(key, {
                id: item.id,
                productId: item.productId,
                productType: item.productType,
                name: item.name,
                price: item.price,
                quantity: item.quantity,
                image: item.image,
                sellerId: item.sellerId,
                sellerName: item.sellerName
              })
            }
          })
          this.cartItems = Array.from(itemMap.values())
          this.cartTotal = this.cartItems.reduce((total, item) => total + (item.price * item.quantity), 0)

          // 检查是否包含二手商品
          this.hasSecondHandItems = this.cartItems.some(item =>
            item.productType === 'SECOND_HAND'
          )

          this.$eventBus.emit('updateCartBadge', this.getTotalQuantity())
        }
      } catch (error) {
        console.error('获取购物车失败:', error)
      }
    },
    // 更新购物车商品数量
    async updateCartItemQuantity(productId, quantity, productType = 'NORMAL') {
      try {
        console.log('updateCartItemQuantity event received:', { productId, quantity, productType });

        // 当数量为0时，查找对应的购物车项并删除
        const cartItem = this.cartItems.find(item =>
          item.productId === productId && item.productType === productType
        );

        if (cartItem) {
          if (quantity === 0) {
            console.log('Removing item from cart:', cartItem);
            await this.removeFromCart(cartItem.id);
          } else {
            console.log('Updating item quantity:', { productId, quantity, productType });
            const response = await request.put(`/cart/update/product/${productId}`, {
              quantity,
              productType: productType
            });

            if (response.code === 200) {
              // 更新成功后发出事件
              this.$eventBus.emit('cartQuantityChanged', {
                productId,
                quantity,
                productType: productType
              });
              // 刷新购物车数据
              await this.fetchCartItems();
            }
          }
        } else {
          console.error('Cart item not found:', { productId, productType });
        }
      } catch (error) {
        console.error('Update cart quantity failed:', error);
        ElMessage.error('更新购物车数量失败');
      }
    },

    // 从购物车移除商品
    async removeFromCart(id) {
      console.log('removeFromCart called with id:', id);
      try {
        const response = await request.delete(`/cart/remove/${id}`);
        console.log('Remove response:', response);

        if (response.code === 200) {
          // 找到被删除的商品
          const item = this.cartItems.find(item => item.id === id);
          if (item) {
            // 发送商品数量变化事件
            this.$eventBus.emit('cartQuantityChanged', {
              productId: item.productId,
              quantity: 0,
              productType: item.productType
            });
          }

          // 刷新购物车数据
          await this.fetchCartItems();
          ElMessage.success('商品已从购物车移除');
        }
      } catch (error) {
        console.error('Remove from cart failed:', error);
        ElMessage.error('移除商品失败');
      }
    },
    //购物车数据
    async addToCart(product) {
      try {
        // 调用后端 API 添加到购物车
        const response = await request.post('/cart/add', {
          productType: product.type || 'NORMAL',
          productId: product.id,
          quantity: 1
        });

        if (response.code === 200) {
          // 直接重新获取购物车数据，确保数据同步
          await this.fetchCartItems();
        }
      } catch (error) {
        ElMessage.error('添加到购物车失败');
      }
    },


    // 获取购物车总数量
    getTotalQuantity() {
      return this.cartItems.reduce((total, item) => total + item.quantity, 0)
    },

    // 获取购物车商品数量
    getCartItemQuantity(productId, productType = 'NORMAL') {
      const item = this.cartItems.find(
        item => item.productId === productId && item.productType === productType
      )
      return item ? item.quantity : 0
    },

    // 处理标签点击
    handleTagClick(tag) {
      this.searchInput = tag.text;
      // 关闭搜索建议框
      this.showSearchSuggestions = false;
      // 跳转到搜索结果页
      this.$router.push({
        path: '/search-results',
        query: {
          query: tag.text
        }
      });
    },

    // 处理搜索
    handleSearch() {
      if (this.searchInput.trim()) {
        // 关闭搜索建议框
        this.showSearchSuggestions = false;
        // 跳转到搜索结果页
        this.$router.push({
          path: '/search-results',
          query: {
            query: this.searchInput.trim()
          }
        });
      }
    },

    // 从 URL 获取搜索词
    getSearchQueryFromUrl() {
      const query = this.$route.query.query;
      if (query) {
        this.searchInput = query;
      }
    },

    // 处理支付
    async handlePayment() {
      if (!this.defaultAddress) {
        ElMessage.warning('请先选择收货地址');
        return;
      }

      try {
        // 创建预订单
        const preOrderRequest = {
          receiverName: this.defaultAddress.name,
          receiverPhone: this.defaultAddress.phone,
          province: this.defaultAddress.province,
          city: this.defaultAddress.city,
          district: this.defaultAddress.district,
          detailAddress: this.defaultAddress.detailAddress,
          cartItemIds: this.cartItems.map(item => item.id),
          totalAmount: this.cartTotal.toFixed(2)
        };

        const preOrderResponse = await request.post('/pay/preorder', preOrderRequest);

        if (preOrderResponse.code !== '200' || !preOrderResponse.data) {
          throw new Error(preOrderResponse.message || '创建预订单失败');
        }

        const { orderNo } = preOrderResponse.data;

        // 保存订单信息到本地存储
        localStorage.setItem('pendingOrderInfo', JSON.stringify({
          orderNo,
          address: this.defaultAddress,
          items: this.cartItems,
          hasSecondHandItems: this.hasSecondHandItems
        }));

        // 创建支付
        const payResponse = await request.post('/pay/create', {
          orderNo: orderNo,
          totalAmount: this.cartTotal.toFixed(2)
        });

        if (payResponse.code === '200' && payResponse.data) {
          const div = document.createElement('div');
          div.innerHTML = payResponse.data;
          document.body.appendChild(div);
          const form = div.querySelector('form');
          if (form) {
            this.showCart = false;
            form.submit();
          }
        }
      } catch (error) {
        console.error('支付请求失败:', error);
        ElMessage.error('支付创建失败，请重试');
      }
    },

    //支付成功的处理方法
    async handlePaymentSuccess(tradeNo) {
      try {
        // 从 localStorage 获取订单信息
        const pendingOrderInfo = JSON.parse(localStorage.getItem('pendingOrderInfo'));
        if (!pendingOrderInfo) {
          console.error('未找到待处理的订单信息');
          return;
        }

        // 创建订单
        const orderRequest = {
          receiverName: pendingOrderInfo.address.name,
          receiverPhone: pendingOrderInfo.address.phone,
          province: pendingOrderInfo.address.province,
          city: pendingOrderInfo.address.city,
          district: pendingOrderInfo.address.district,
          detailAddress: pendingOrderInfo.address.detailAddress,
          cartItemIds: pendingOrderInfo.items.map(item => item.id),
          tradeNo: tradeNo
        };

        console.log('创建订单请求:', orderRequest);
        const orderResponse = await request.post('/pay/orders/create', orderRequest);

        if (orderResponse.code === '200') {
          ElMessage.success('订单创建成功');
          // 清空购物车
          this.cartItems = [];
          this.cartTotal = 0;
          this.$eventBus.emit('updateCartBadge', 0);
          // 清除待处理订单信息
          localStorage.removeItem('pendingOrderInfo');
          // 刷新页面或跳转到订单列表
          this.$router.push('/orders');
        } else {
          ElMessage.error('订单创建失败');
        }
      } catch (error) {
        console.error('创建订单失败:', error);
        ElMessage.error('订单创建失败，请联系客服');
      }
    },

    // 解析地址字符串
    parseAddress(address) {
      const regex = /^(.*?省)(.*?市)(.*?)(.*)$/;
      const match = address.match(regex);
      if (match) {
        return {
          province: match[1],
          city: match[2],
          district: match[3],
          detail: match[4]
        };
      }
      return null;
    }
  },
  mounted() {
    // 组件加载时检查登录状态
    const token = localStorage.getItem('token')
    const userInfoStr = localStorage.getItem('userInfo')
    if (token && userInfoStr) {
      this.userInfo = JSON.parse(userInfoStr)
      this.fetchDefaultAddress()
      this.fetchCartItems()
    } else {
      this.userInfo = false
    }
    this.getSearchQueryFromUrl();

    // 确保先移除可能存在的旧事件监听
    this.$eventBus.off('addToCart')
    this.$eventBus.off('updateCartItemQuantity')
    this.$eventBus.off('getCartQuantity')

    // 重新添加事件监听
    this.$eventBus.on('addToCart', async (product) => {
      try {
        const response = await request.post('/cart/add', {
          productId: product.id,
          productType: product.type,
          quantity: 1
        })
        if (response.code === 200) {
          //成功后发出事件
          this.$eventBus.emit('cartQuantityChanged', {
            productId: product.id,
            quantity: 1
          })
          // 刷新购物车数据
          await this.fetchCartItems()
        }
      } catch (error) {
        console.error('Add to cart failed:', error)
        ElMessage.error('添加到购物车失败')
      }
    })

    this.$eventBus.on('updateCartItemQuantity', async (productId, quantity, type) => {
      try {
        console.log('updateCartItemQuantity event received:', { productId, quantity, type });

        // 当数量为0时，查找对应的购物车项并删除
        const cartItem = this.cartItems.find(item =>
          item.productId === productId && item.productType === type
        );

        if (cartItem) {
          if (quantity === 0) {
            console.log('Removing item from cart:', cartItem);
            await this.removeFromCart(cartItem.id);
          } else {
            console.log('Updating item quantity:', { productId, quantity, type });
            const response = await request.put(`/cart/update/product/${productId}`, {
              quantity,
              productType: type
            });

            if (response.code === 200) {
              // 更新成功后发出事件
              this.$eventBus.emit('cartQuantityChanged', {
                productId,
                quantity,
                productType: type
              });
              // 刷新购物车数据
              await this.fetchCartItems();
            }
          }
        } else {
          console.error('Cart item not found:', { productId, type });
        }
      } catch (error) {
        console.error('Update cart quantity failed:', error);
        ElMessage.error('更新购物车数量失败');
      }
    });

    this.$eventBus.on('getCartQuantity', ({ productId, callback, productType }) => {
      const item = this.cartItems.find(
        item => item.productId === productId && item.productType === productType
      )
      callback(item ? item.quantity : 0)
    })

    // 监听支付结果
    window.addEventListener('message', (event) => {
      if (event.data.type === 'payment_result') {
        const { orderId, status } = event.data;
        this.updateOrderStatus(orderId, status);

        if (status === 'PAID') {
          ElMessage.success('支付成功');
          // 刷新购物车数据
          this.fetchCartItems();
        } else {
          ElMessage.error('支付失败');
        }
      }
    });

    //支付成功的监听
    window.addEventListener('message', async (event) => {
      if (event.data.type === 'payment_success' && event.data.tradeNo) {
        try {
          // 从 localStorage 获取订单信息
          const pendingOrderInfo = JSON.parse(localStorage.getItem('pendingOrderInfo'));
          if (!pendingOrderInfo) {
            console.error('未找到待处理的订单信息');
            return;
          }

          // 创建订单
          const orderRequest = {
            receiverName: pendingOrderInfo.address.name,
            receiverPhone: pendingOrderInfo.address.phone,
            province: pendingOrderInfo.address.province,
            city: pendingOrderInfo.address.city,
            district: pendingOrderInfo.address.district,
            detailAddress: pendingOrderInfo.address.detailAddress,
            cartItemIds: pendingOrderInfo.items.map(item => item.id),
            tradeNo: event.data.tradeNo
          };

          console.log('创建订单请求:', orderRequest);
          const orderResponse = await request.post('/pay/orders/create', orderRequest);

          if (orderResponse.code === '200') {
            ElMessage.success('订单创建成功');
            // 清空购物车
            this.cartItems = [];
            this.cartTotal = 0;
            this.$eventBus.emit('updateCartBadge', 0);
            // 清除待处理订单信息
            localStorage.removeItem('pendingOrderInfo');
            // 刷新页面或跳转到订单列表
            this.$router.push('/orders');
          } else {
            ElMessage.error('订单创建失败');
          }
        } catch (error) {
          console.error('创建订单失败:', error);
          ElMessage.error('订单创建失败，请联系客服');
        }
      }
    });

    // 检查是否有上次登出的信息
    const lastLogoutInfo = sessionStorage.getItem('lastLogoutInfo');
    const lastRequestError = sessionStorage.getItem('lastRequestError');

    if (lastLogoutInfo) {
      console.log('Last logout info:', JSON.parse(lastLogoutInfo));
      sessionStorage.removeItem('lastLogoutInfo');
    }

    if (lastRequestError) {
      console.log('Last request error:', JSON.parse(lastRequestError));
      sessionStorage.removeItem('lastRequestError');
    }

    //登录成功事件监听
    this.$eventBus.on('login-success', (data) => {
      this.userInfo = data.user;
      this.showLoginDialog = false;
      this.fetchDefaultAddress();
      this.fetchCartItems();
    });
  },
  unmounted() {
    // 确保组件卸载时清理所有事件监听
    this.$eventBus.off('addToCart')
    this.$eventBus.off('updateCartItemQuantity')
    this.$eventBus.off('getCartQuantity')

    // 清理支付相关的事件监听
    window.removeEventListener('message', this.handlePaymentResult);

    // 移除登录成功事件监听
    this.$eventBus.off('login-success');
  },
  watch: {
    '$route'(to) {
      if (to.path === '/search-results') {
        this.getSearchQueryFromUrl();
      }
    },
    showCart: {
      handler(newVal) {
        if (newVal) {
          this.fetchCartItems();
        }
      },
    }
  }
}
</script>

<style scoped>
.header {
  display: flex;
  position: fixed;
  width: 100%;
  background-color: white;
  z-index: 999;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header_box {
  display: flex;
  flex-direction: row;
  flex: 1;
  border-bottom: solid 1px rgb(222, 221, 221);
  padding: 4px 10px;
}

.header_row {
  width: 100%;
  align-items: center;
}

.header_search {
  display: flex;
  align-items: center;
  width: 100%;
  position: relative;
}

.search-input-container {
  display: flex;
  align-items: center;
  width: 100%;
  position: relative;
  background: #f7f7f7;
  border-radius: 24px;
  padding: 4px 12px;
  border: 1px solid rgba(0, 0, 0, 0.2);
}

.search-input-container:focus-within {
  border-color: #e0e0e0;
  background: white;
}

.search_input {
  flex: 1;
  height: 40px;
  border: none;
  background: transparent;
  font-size: 14px;
  outline: none;
}

.search_input::placeholder {
  color: #666;
}

.search-input-container .el-icon {
  cursor: pointer;
}

.search-suggestions .hot-searches,
.search-suggestions .store-categories {
  margin-bottom: 20px;
}

.search-suggestions h4 {
  font-size: 14px;
  color: #333;
  margin-bottom: 12px;
}

.search-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.search-tag {
  padding: 6px 12px;
  background: #f7f7f7;
  border-radius: 4px;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  transition: background-color 0.2s;
}

.search-tag:hover {
  background: #e0e0e0;
}

.header_cart {
  padding: 10px 24px;
  background-color: rgb(246, 247, 249);
  border-radius: 24px;
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 1vh;
  border: solid 1px rgba(0, 0, 0, 0.1);
}

.header_cart:hover {
  background-color: rgba(0, 0, 0, 0.1);
}

.header_operation {
  display: flex;
  flex-direction: row;
  justify-content: center;
  align-items: center;
}

.header_operation:hover {
  background-color: rgba(0, 0, 0, 0.1);
  border-radius: 4px;
  padding: 10px 0;
  display: flex;
  flex-direction: row;
  justify-content: center;
  align-items: center;
}

.drawer_img {
  height: 5vh;
  width: 5vh;
}

.drawer_part {
  display: flex;
  flex-direction: column;
  width: 100%;
  padding: 5px 0;
  gap: 5px;
}

.drawer_part_line {
  gap: 8px;
  font-family: 'A';
  padding: 2px 4px;
}

.drawer_part_line:hover {
  background-color: rgba(0, 0, 0, 0.1);
  border-radius: 12px;
}

.drawer_img_hover {
  padding: 6px;
  height: 5vh;
  width: 5vh;
}

.drawer_img_hover:hover {
  background-color: rgba(0, 0, 0, 0.1);
  padding: 6px;
  border-radius: 50%;
}

.cart_drawer_content {
  height: 70vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.go_shop {
  cursor: pointer;
  transition: color 0.2s;
  color: #108910;
}

.go_shop:hover {
  text-decoration: underline;
  text-decoration-color: #108910;
}

.cart_drawer_content_img {
  height: 32px;
  width: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.cart_drawer_content1 {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  gap: 8px;
  border-bottom: solid 1px rgb(242, 242, 242);
}

.cart_drawer_content1_icon {
  width: 35px;
  height: 35px;
  border-radius: 50px;
}

.cart_drawer_content1_img {
  width: 45px;
  height: 45px;
  object-fit: cover;
  border-radius: 4px;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-bottom: 1px solid #eee;
}

.cart-item-info {
  flex: 1;
  margin-right: 12px;
}

.cart-item-title {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.product-name {
  font-size: 14px;
  font-weight: bold;
  color: #333;
  margin-right: 8px;
}

.quantity {
  font-size: 12px;
  color: #666;
}

.cart-item-price {
  text-align: right;
}

.current-price {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.original-price {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
}

.cart-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 12px;
  background: white;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cart-total {
  font-size: 14px;
}

.total-price {
  font-size: 18px;
  font-weight: bold;
  color: #108910;
}

.cart-footer .el-button {
  padding: 12px 32px;
}

.address_drawer {
  height: 100vh;
  width: 100vh;
  background-color: rgba(0, 0, 0, 0.3);
  z-index: 1;
  position: absolute;
}

.address_dialog {
  padding: 8px;
}

.address_btn:hover {
  background-color: rgba(0, 0, 0, 0.2);
  border-radius: 20px;
  padding: 0 8px;
}

.el-radio__inner:hover {
  border-color: #108910;
}

.el-radio__input.is-checked .el-radio__inner {
  background-color: #108910;
  border-color: #108910;
}

.el-dialog__header {
  padding: 0;
}

input.address_input {
  font-size: 12px;
  line-height: 32px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 0 8px;
  outline: none;
  transition: border-color 0.2s cubic-bezier(0.645, 0.045, 0.355, 1);
  flex: 1;
}

input.address_input:focus {
  border-color: #108910;
}

input.address_input::placeholder {
  color: #c0c4cc;
}

.el-input__wrapper {
  padding: 4px 12px;
}

.el-input__inner {
  height: 40px;
  font-size: 16px;
}

.el-button {
  border: none;
  background-color: rgb(16, 137, 16);
}

.el-button:hover {
  background-color: rgb(13, 115, 13);
}

.cart_pay {
  position: absolute;
  bottom: 0;
}

.cart_drawer {
  padding-bottom: 0;
}

.back-button {
  display: flex;
  flex-direction: row;
  justify-content: center;
  align-items: center;
  padding: 8px;
  border-radius: 24px;
  background-color: white;
  box-shadow: rgba(50, 50, 93, 0.25) 0px 6px 12px -2px, rgba(0, 0, 0, 0.3) 0px 3px 7px -3px;
  transition: all 0.3s ease;
}

.back-button:hover {
  box-shadow: rgba(0, 0, 0, 0.19) 0px 10px 20px, rgba(0, 0, 0, 0.23) 0px 6px 6px;
  transform: translateY(-2px);
}

.back-button-icon {
  color: #666;
  transition: all 0.3s ease;
}

.back-button:hover .back-button-icon {
  color: #108910;
  transform: translateX(-2px);
}
</style>