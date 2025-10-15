<template>
  <div class="shop-view">
    <el-container>
      <el-header style="padding: 0;">
        <HeaderView />
      </el-header>
      <el-container>
        <el-aside width="36vh" class="aside-scrollable">
          <MenuView @category-selected="handleCategorySelected" />
        </el-aside>
        <el-main class="main-scrollable">
          <!-- 替换为新的绿色主题横幅 -->
          <div class="relative h-[70px] w-full overflow-hidden bg-gradient-to-r from-[#3a634d] to-[#579572]">
            <!-- 主背景装饰 -->
            <div class="absolute inset-0">
              <div v-for="i in 50" :key="i"
                :style="{
                  left: `${Math.random() * 100}%`,
                  top: `${Math.random() * 100}%`
                }"
                class="absolute w-2 h-2 rounded-full bg-[#FFD700]/40 animate-twinkle">
              </div>
            </div>
            <!-- 光束效果 -->
            <div class="absolute left-0 h-full w-1/3">
              <div v-for="i in 3" :key="i"
                :style="{
                  left: `${15 + i * 10}%`,
                  transform: `rotate(${-15 + i * 10}deg)`
                }"
                class="absolute h-full w-[2px] bg-gradient-to-b from-[#579572]/20 to-[#579572]/40 animate-pulse">
              </div>
            </div>
            <!-- 右侧装饰图形 -->
            <div class="absolute right-0 top-0 h-full w-1/4">
              <div class="absolute right-0 h-full w-full bg-gradient-to-l from-white/10 to-transparent transform skew-x-12"></div>
              <div class="absolute right-10 h-full w-full bg-gradient-to-l from-white/5 to-transparent transform -skew-x-12"></div>
            </div>
            <!-- 内容区域 -->
            <div class="relative flex h-full items-center justify-center">
              <div class="text-center">
                <h2 class="text-2xl font-bold tracking-wider text-white">
                  <span class="bg-clip-text text-transparent bg-gradient-to-r from-[#f9f4dc] to-[#f9d367]">
                    2025 开启盛典篇章
                  </span>
                </h2>
              </div>
            </div>
            <!-- 边框光晕 -->
            <div class="absolute inset-x-0 top-0 h-[1px] bg-gradient-to-r from-transparent via-[#579572]/30 to-transparent"></div>
            <div class="absolute inset-x-0 bottom-0 h-[1px] bg-gradient-to-r from-transparent via-[#579572]/30 to-transparent"></div>
          </div>

          <!-- 多分类展示模式 -->
          <template v-if="!isSingleCategory">
            <div class="show_part" v-for="type in productTypes" :key="type.id">
              <el-row class="show_part_title" justify="space-between">
                <el-text tag="b" style="font-size: 20px;color:rgb(51,52,55);">{{ type.name
                  }}</el-text>
                <el-row align="middle" style="gap:8px">
                  <el-text class="see_all" tag="b" style="font-size: 13px;color:rgb(51,52,55)"
                    @click="viewAllProducts(type)">查看全部</el-text>
                  <el-icon color="rgb(51,52,55)" :size="8">
                    <ArrowRight />
                  </el-icon>
                  <div class="but">
                    <el-image class="but_img" :src="left"
                      @click="type.currentPage > 1 && changePage(type, type.currentPage - 1, false)"
                      :class="{ disabled: type.currentPage <= 1 }" />
                  </div>
                  <div class="but1">
                    <el-image class="but_img" :src="right"
                      @click="type.hasNext && changePage(type, type.currentPage + 1, false)"
                      :class="{ disabled: !type.hasNext }" />
                  </div>
                </el-row>
              </el-row>
              <div v-if="loading" class="loading-placeholder">
                <el-skeleton :rows="3" animated />
              </div>
              <template v-else>
                <Goods v-if="getPageGoods(type)" :goodsList="getPageGoods(type)" />
                <el-empty v-else description="暂无商品数据" />
              </template>
            </div>
          </template>

          <!-- 单分类展示模式 -->
          <template v-else>
            <div class="show_part">
              <el-row class="show_part_title" align="middle" style="gap: 12px">
                <el-icon class="back-icon" @click="backToAllCategories">
                  <ArrowLeft />
                </el-icon>
                <el-text tag="b" style="font-size: 20px;color:rgb(51,52,55)">{{ currentType.name }}</el-text>
              </el-row>
              <div v-if="loading" class="loading-placeholder">
                <el-skeleton :rows="5" animated />
              </div>
              <template v-else>
                <el-scrollbar height="calc(100vh - 260px)" class="goods-scrollbar">
                  <div style="padding: 0 20px;">
                    <Goods v-if="getPageGoods(currentType)" :goodsList="getPageGoods(currentType)" />
                    <el-empty v-if="getPageGoods(currentType).length === 0" description="暂无商品数据" />
                  </div>
                </el-scrollbar>
              </template>
              <!-- 分页器 -->
              <div class="pagination-container">
                <el-pagination v-model:current-page="currentType.currentPage" v-model:page-size="currentType.pageSize"
                  :total="currentType.total" layout="prev, pager, next"
                  @current-change="(page) => changePage(currentType, page, true)" background class="pagination" />
              </div>
            </div>
          </template>

          <PostItem 
            v-if="showPostModal" 
            @close="showPostModal = false"
            @refresh="fetchProducts"
          />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { ArrowRight, ArrowLeft } from '@element-plus/icons-vue'
import Goods from '@/components/GoodsView.vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import PostItem from '@/components/PostItem.vue'

export default {
  name: 'ShopView',
  components: {
    ArrowRight,
    ArrowLeft,
    Goods,
    PostItem,
  },
  data() {
    return {
      productTypes: [],
      currentType: null,
      isSingleCategory: false,
      loading: false,
      carouselList: [
        require('./images/scrollA.png'),
        require('./images/scrollB.png'),
        require('./images/scrollC.png')
      ],
      left: require('./images/left.png'),
      right: require('./images/right.png'),
      showPostModal: false,
    }
  },
  methods: {
    // 初始化商品类型和商品数据
    async initializeData() {
      this.loading = true
      try {
        const response = await request.get('/products/types')
        if (response.code === 200) {
          this.productTypes = response.data.map(type => ({
            ...type,
            products: [],
            currentPage: 1,
            pageSize: 8,
            total: 0,
            hasNext: false,
            hasPrevious: false,
            viewingAll: false
          }))
          await Promise.all(this.productTypes.map(this.loadTypeProducts))
        }
      } catch (error) {
        ElMessage.error('获取商品类型失败')
      } finally {
        this.loading = false
      }
    },

    // 加载分类商品
    async loadTypeProducts(type) {
      try {
        const url = type.viewingAll ?
          `/products/type/${type.id}/full` :
          `/products/type/${type.id}/simple`

        const params = {
          page: type.currentPage - 1,
          size: type.pageSize
        }

        const response = await request.get(url, { params })
        if (response.code === 200) {
          const data = response.data
          if (type.viewingAll) {
            type.products = data.content.map(this.transformProduct)
            type.total = data.totalElements
            type.hasNext = data.hasNext
            type.hasPrevious = data.hasPrevious
            type.number = data.number + 1
          } else {
            type.products = data.products.map(this.transformProduct)
            type.hasNext = data.hasNext
            type.hasPrevious = data.hasPrevious
          }
        }
      } catch (error) {
        ElMessage.error(`获取${type.name}商品失败`)
      }
    },

    // 转换商品数据格式以适配 Goods 组件
    transformProduct(product) {
      return {
        productId: product.id,
        productType: 'NORMAL',
        img: product.imageUrl,
        price: product.price,
        title: product.name,
        description: product.description,
        sale: `库存${product.status === 'ACTIVE' ? '充足' : '不足'}`,
        showText: false
      }
    },

    // 获取当前页面商品
    getPageGoods(type) {
      return type?.products || []
    },

    // 切换页面
    async changePage(type, page) {
      if (!type) return
      type.currentPage = page
      await this.loadTypeProducts(type)
    },

    // 查看全部商品
    async viewAllProducts(type) {
      this.currentType = type
      this.isSingleCategory = true
      type.viewingAll = true
      type.pageSize = 16
      type.currentPage = 1
      await this.loadTypeProducts(type)
    },

    // 返回多分类视图
    async backToAllCategories() {
      if (this.currentType) {
        this.currentType.viewingAll = false
        this.currentType.pageSize = 8
        this.currentType.currentPage = 1
        await this.loadTypeProducts(this.currentType)
      }
      this.currentType = null
      this.isSingleCategory = false
      this.currentType = null;
      // 发送返回事件，通知Menu组件重置分类选择
      this.$eventBus.emit('backToAllCategories');
    },

    // 处理分类选择
    handleCategorySelected(category) {
      const type = this.productTypes.find(t => t.name === category)
      if (type) {
        this.viewAllProducts(type)
      }
    },

    async fetchProducts() {
      await this.initializeData();
    },
  },
  mounted() {
    this.initializeData()
  }
}
</script>
<style scoped>
@keyframes twinkle {
  0%, 100% {
    opacity: 0.15;
    transform: scale(1);
    filter: blur(2px);
  }
  50% {
    opacity: 0.6;
    transform: scale(2.5);
    filter: blur(3px);
  }
}

.animate-twinkle {
  animation: twinkle 3s ease-in-out infinite;
  animation-delay: calc(var(--tw-translate-x) * 0.1s);
}

.animate-pulse {
  animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 0.6;
  }
  50% {
    opacity: 0.3;
  }
}

.shop-view {
  height: 100vh;
  background-color: white;
}

.aside-scrollable {
  overflow-y: auto;
  height: calc(100vh - 60px);
  background-color: white;
  border-right: 1px solid #f0f0f0;
}

.main-scrollable {
  overflow-y: auto;
  height: calc(100vh - 60px);
  background-color: white;
  padding: 20px;
}

.show_part_title {
  padding: 16px;
  box-shadow: rgba(33, 35, 38, 0.1) 0px 10px 10px -10px;
}

.see_all {
  cursor: pointer;
}

.see_all:hover {
  color: rgb(16, 137, 16) !important;
}

.but,
.but1 {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background-color: rgb(245, 245, 245);
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
}

.but:hover,
.but1:hover {
  background-color: #e0e0e0;
}

.but_img {
  width: 12px;
  height: 12px;
}

.but_img.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.loading-placeholder {
  padding: 20px;
}


.back-icon {
  cursor: pointer;
}

.back-icon:hover {
  color: rgb(16, 137, 16);
}

.pagination-container {
  position: absolute;
  bottom: 0;
  width: calc(100% - 50vh);
  display: flex;
  justify-content: center;
}

.pagination {
  margin: 8px 0;
}

.goods-scrollbar {
  margin: 0 -20px;
  padding-bottom: 20px;
}

.goods-scrollbar :deep(.el-scrollbar__bar.is-horizontal) {
  display: none;
}

.goods-scrollbar :deep(.el-scrollbar__bar.is-vertical) {
  display: none;
}

.goods-scrollbar :deep(.el-scrollbar__wrap) {
  overflow-x: hidden;
  margin-bottom: 0 !important;
}
</style>