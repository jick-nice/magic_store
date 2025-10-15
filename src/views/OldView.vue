<template>
    <div class="old-view">
        <el-container>
            <el-header style="padding: 0;">
                <HeaderView />
            </el-header>
            <el-container>
                <el-aside width="36vh" class="aside-scrollable">
                    <MenuView @category-selected="handleCategorySelected" />
                </el-aside>
                <el-main class="main-scrollable">
                    <div class="top-container">
                        <div v-if="isSingleCategory"
                            class="w-full bg-gradient-to-r from-gray-50 via-white to-gray-50 shadow-lg py-4 relative overflow-hidden">
                            <div
                                class="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-[#3a634d] via-[#579572] to-[#3a634d]">
                            </div>
                            <div class="max-w-7xl mx-auto px-8">
                                <div
                                    class="flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
                                    <!-- 价格筛选 -->
                                    <div class="flex flex-col md:flex-row items-start md:items-center gap-4 md:gap-6">
                                        <span class="text-gray-700 font-semibold text-lg flex items-center">
                                            <el-icon class="text-[#3a634d] mr-2">
                                                <Sort />
                                            </el-icon>
                                            价格排序
                                        </span>
                                        <div class="flex items-center gap-3">
                                            <button :class="{
                                                'bg-white/70 text-gray-500 shadow-sm': !priceSort || priceSort !== 'asc',
                                                'bg-gradient-to-r from-[#3a634d] to-[#579572] text-white shadow-lg': priceSort === 'asc'
                                            }"
                                                class="rounded-button px-4 py-2 flex items-center gap-2 transition-all duration-500 hover:scale-105 hover:shadow-lg backdrop-blur-sm"
                                                @click="handlePriceSort('asc')">
                                                <el-icon>
                                                    <SortUp />
                                                </el-icon>
                                                <span class="whitespace-nowrap font-medium">价格升序</span>
                                            </button>
                                            <button :class="{
                                                'bg-white/70 text-gray-500 shadow-sm': !priceSort || priceSort !== 'desc',
                                                'bg-gradient-to-r from-[#3a634d] to-[#579572] text-white shadow-lg': priceSort === 'desc'
                                            }"
                                                class="rounded-button px-4 py-2 flex items-center gap-2 transition-all duration-500 hover:scale-105 hover:shadow-lg backdrop-blur-sm"
                                                @click="handlePriceSort('desc')">
                                                <el-icon>
                                                    <SortDown />
                                                </el-icon>
                                                <span class="whitespace-nowrap font-medium">价格降序</span>
                                            </button>
                                        </div>
                                    </div>

                                    <!-- 成色筛选 -->
                                    <div class="flex flex-col md:flex-row items-start md:items-center gap-4 md:gap-6">
                                        <span class="text-gray-700 font-semibold text-lg flex items-center">
                                            <el-icon class="text-[#3a634d] mr-2">
                                                <Star />
                                            </el-icon>
                                            商品成色
                                        </span>
                                        <div class="flex flex-wrap gap-3">
                                            <button v-for="(label, value) in conditionMap" :key="value" :class="[
                                                'rounded-button px-4 py-2 transition-all duration-500 hover:scale-105 hover:shadow-lg backdrop-blur-sm',
                                                condition === value
                                                    ? 'bg-gradient-to-r from-[#3a634d] to-[#579572] text-white shadow-lg'
                                                    : 'bg-white/70 text-gray-500 shadow-sm'
                                            ]" @click="handleCondition(value)" style="z-index: 1;">
                                                <span class="whitespace-nowrap font-medium">{{ label }}</span>
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <!-- 装饰元素 -->
                            <div
                                class="absolute top-1/2 right-0 transform -translate-y-1/2 w-20 h-20 bg-gradient-to-l from-[#579572]/20 to-transparent rounded-full blur-2xl">
                            </div>
                        </div>
                        <div v-if="!isSingleCategory" class="action-buttons">
                            <div class="flex items-center space-x-2">
                                <el-image :src="require('@/components/images/old.png')"
                                    style="width: 20px; height: 20px;" />
                                <span
                                    class="text-lg font-medium bg-clip-text text-transparent bg-gradient-to-r from-gray-700 to-gray-900">
                                    闲置交易
                                </span>
                            </div>
                            <div class="flex items-center space-x-4">
                                <button
                                    class="rounded-button whitespace-nowrap px-4 py-2 bg-gradient-to-r from-gray-800 to-gray-900 hover:from-gray-900 hover:to-black text-white font-medium text-sm transition-all duration-300 transform hover:scale-105 shadow-lg hover:shadow-xl flex items-center space-x-2"
                                    @click="postItem">
                                    <el-icon>
                                        <CirclePlusFilled />
                                    </el-icon>
                                    <span>挂上闲置</span>
                                </button>
                                <button
                                    class="rounded-button whitespace-nowrap px-4 py-2 bg-gradient-to-r from-gray-100 to-white hover:from-gray-200 hover:to-gray-100 text-gray-900 font-medium text-sm border border-gray-300 transition-all duration-300 transform hover:scale-105 shadow-md hover:shadow-lg flex items-center space-x-2"
                                    @click="viewMyItems">
                                    <el-image :src="require('./images/PostOld.png')"
                                        style="width: 20px; height: 20px;" />
                                    <span>我的闲置</span>
                                </button>
                            </div>
                        </div>
                    </div>

                    <!-- 多分类展示模式 -->
                    <template v-if="!isSingleCategory">
                        <div class="show_part" v-for="type in productTypes" :key="type.id">
                            <el-row class="show_part_title" justify="space-between">
                                <el-text tag="b" style="font-size: 20px;color:rgb(51,52,55)">{{ type.name }}</el-text>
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
                            <div class="show_part">
                                <el-row class="show_part_title" align="middle" style="gap: 12px">
                                    <el-icon class="back-icon" @click="backToAllCategories">
                                        <ArrowLeft />
                                    </el-icon>
                                    <el-text tag="b" style="font-size: 20px;color:rgb(51,52,55)">{{ currentType.name
                                        }}</el-text>
                                </el-row>
                                <div v-if="loading" class="loading-placeholder">
                                    <el-skeleton :rows="5" animated />
                                </div>
                                <template v-else>
                                    <el-scrollbar height="calc(100vh - 275px)" class="goods-scrollbar">
                                        <div style="padding: 0 20px;">
                                            <Goods v-if="getPageGoods(currentType)"
                                                :goodsList="getPageGoods(currentType)" />
                                            <el-empty v-if="getPageGoods(currentType).length === 0"
                                                description="暂无商品数据" />
                                        </div>
                                    </el-scrollbar>
                                </template>
                                <!-- 分页器 -->
                                <div class="pagination-container">
                                    <el-pagination v-model:current-page="currentType.currentPage"
                                        v-model:page-size="currentType.pageSize" :total="currentType.total"
                                        layout="prev, pager, next"
                                        @current-change="(page) => changePage(currentType, page, true)" background
                                        class="pagination" />
                                </div>
                            </div>
                        </div>
                    </template>
                    <PostItem v-if="showPostDialog" @close="showPostDialog = false" />
                    <MyItems v-if="showMyItemsDialog" @close="showMyItemsDialog = false" />
                </el-main>
            </el-container>
        </el-container>
    </div>
</template>

<script>
import {
    ArrowRight,
    ArrowLeft,
    CirclePlusFilled,
    Sort,
    SortUp,
    SortDown,
    Star
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import Goods from '@/components/GoodsView.vue'
import left from './images/left.png'
import right from './images/right.png'
import PostItem from '../components/PostItem.vue'
import MyItems from '../components/MyItems.vue'
import request from '@/utils/request'

export default {
    name: 'OldView',
    components: {
        CirclePlusFilled,
        ArrowRight,
        ArrowLeft,
        Sort,
        SortUp,
        SortDown,
        Star,
        Goods,
        PostItem,
        MyItems
    },
    data() {
        return {
            productTypes: [],
            currentType: null,
            isSingleCategory: false,
            loading: false,
            left,
            right,
            showPostDialog: false,
            showMyItemsDialog: false,
            priceSort: '',
            condition: '',
            conditionMap: {
                new: '全新',
                almost_new: '9成新',
                good: '8成新',
                may_good: '7成新',
                others: '其他'
            }
        }
    },
    methods: {
        async initializeData() {
            this.loading = true
            try {
                const response = await request.get('/second-hand-products/types')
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
                    for (const type of this.productTypes) {
                        await this.loadTypeProducts(type)
                    }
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
                    `/second-hand-products/type/${type.id}/full` :
                    `/second-hand-products/type/${type.id}/simple`

                const params = {
                    page: type.currentPage - 1, // 转换为后端的页码（从0开始）
                    size: type.pageSize
                }

                // 只在全视图模式下添加排序和筛选参数
                if (type.viewingAll) {
                    if (this.condition) {
                        params.condition = this.condition;
                    }
                    if (this.priceSort) {
                        params.sort = `price,${this.priceSort}`;
                    }
                }

                const response = await request.get(url, { params })

                if (response && response.code === 200 && response.data) {
                    const data = response.data
                    if (type.viewingAll) {
                        // 处理完整视图的响应
                        type.products = data.content.map(product => ({
                            ...this.transformProduct(product),
                            productType: 'SECOND_HAND'
                        }))
                        type.total = data.totalElements
                        type.currentPage = data.currentPage + 1 // 转换为前端的页码（从1开始）
                        type.hasNext = data.hasNext
                        type.hasPrevious = data.hasPrevious
                        type.totalPages = data.totalPages
                    } else {
                        // 处理简单视图的响应
                        if (Array.isArray(data.products)) {
                            type.products = data.products.map(product => ({
                                ...this.transformProduct(product),
                                productType: 'SECOND_HAND'
                            }))
                        } else {
                            type.products = []
                        }
                        type.hasNext = !!data.hasNext
                        type.hasPrevious = !!data.hasPrevious
                    }
                }
            } catch (error) {
                console.error('加载商品失败:', error)
                ElMessage.error(error.message || `获取${type.name}商品失败`)
                type.products = []
                type.total = 0
                type.hasNext = false
                type.hasPrevious = false
            }
        },

        // 转换商品数据格式以适配 Goods 组件
        transformProduct(product) {
            return {
                productId: product.id,
                productType: 'SECOND_HAND',
                img: product.imageUrl,
                title: product.name,
                price: product.price,
                oldPrice: product.oldPrice,
                oldLevel: product.condition === 'new' ? '全新' :
                    product.condition === 'almost_new' ? '9新' :
                        product.condition === 'good' ? '8新' :
                            product.condition === 'may_good' ? '7新' :
                                product.condition === 'others' ? '其他' : '其他',
                description: product.description,
                sale: '库存充足'
            }
        },

        // 获取成色标签
        getConditionLabel(condition) {
            const conditionMap = {
                new: '全新',
                almost_new: '9成新',
                good: '8成新',
                may_good: '7成新',
                others: '其他'
            }
            return conditionMap[condition] || condition
        },

        // 获取当前页面商品
        getPageGoods(type) {
            return type?.products || []
        },

        // 切换页面
        async changePage(type, page, isFullView) {
            if (!type) return
            type.currentPage = page
            type.viewingAll = isFullView // 确保设置正确的视图模式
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
            this.priceSort = ''
            this.condition = ''
            this.$eventBus.emit('backToAllCategories')
        },

        // 处理分类选择
        handleCategorySelected(category) {
            const type = this.productTypes.find(t => t.name === category)
            if (type) {
                this.viewAllProducts(type)
            }
        },

        // 处理价格排序
        async handlePriceSort(sort) {
            this.priceSort = this.priceSort === sort ? '' : sort
            if (this.currentType) {
                await this.loadTypeProducts(this.currentType)
            }
        },

        // 处理成色筛选
        async handleCondition(condition) {
            // 如果点击当前已选中的条件，则取消选择
            if (this.condition === condition) {
                this.condition = '';
            } else {
                this.condition = condition;
            }

            // 如果在单分类视图中，重新加载商品
            if (this.currentType) {
                this.currentType.currentPage = 1; // 注意这里是1而不是0
                await this.loadTypeProducts(this.currentType);
            } else {
                // 在多分类视图中，需要重新加载所有分类
                for (const type of this.productTypes) {
                    type.currentPage = 1;
                    await this.loadTypeProducts(type);
                }
            }
        },

        // 发布闲置
        postItem() {
            this.showPostDialog = true
        },

        // 查看我的闲置
        viewMyItems() {
            this.showMyItemsDialog = true
        }
    },
    mounted() {
        this.initializeData()
    },
    watch: {
        async '$route.path'(newPath) {
            if (newPath === '/old') {
                await this.initializeData()
            }
        }
    }
}
</script>

<style scoped>
.old-view {
    height: 100vh;
    display: flex;
    flex-direction: column;
}

.show_part {
    flex: 1;
    display: flex;
    flex-direction: column;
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

.main-scrollable {
    overflow-y: auto;
    height: calc(100vh - 60px);
}

.aside-scrollable {
    overflow-y: auto;
    height: calc(100vh - 60px);
    border-right: 1px solid #f0f0f0;
}

.show_part_title {
    padding: 16px;
    box-shadow: rgba(33, 35, 38, 0.1) 0px 10px 10px -10px;
}

.top-container {
    display: flex;
    flex-direction: row;
    align-content: center;
    border-bottom: solid 1px rgba(0, 0, 0, 0.1);
    padding-bottom: 12px;
}

.but {
    width: 24px;
    height: 24px;
    border-radius: 24px;
    background-color: rgb(245, 245, 245);
    display: flex;
    justify-content: center;
    align-items: center;
    cursor: pointer;
}

.but:hover {
    background-color: rgb(235, 235, 235);
}

.but1 {
    width: 24px;
    height: 24px;
    border-radius: 24px;
    background-color: rgb(245, 245, 245);
    display: flex;
    justify-content: center;
    align-items: center;
    cursor: pointer;
}

.but1:hover {
    background-color: rgb(235, 235, 235);
}

.but_img {
    width: 12px;
    height: 12px;
}

.but_img.disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

.back-icon {
    cursor: pointer;
}

.back-icon:hover {
    color: rgb(16, 137, 16);
}

.loading-placeholder {
    padding: 20px;
    width: 100%;
}

.filter-container {
    display: flex;
    flex-direction: column;
    gap: 12px;
    width: 100%;
}

.filter-group {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.button-group {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
}

.filter-button {
    padding: 6px 12px;
    border: 1px solid #dcdfe6;
    background: white;
    border-radius: 4px;
    font-size: 13px;
    cursor: pointer;
    transition: all 0.3s;
    color: #606266;
}

.filter-button:hover {
    color: rgb(16, 137, 16);
    border-color: rgb(16, 137, 16);
}

.filter-button.active {
    background: rgb(16, 137, 16);
    color: white;
    border-color: rgb(16, 137, 16);
}

.action-buttons {
    display: flex;
    flex-direction: row;
    justify-content: space-between;
    gap: 12px;
    margin-left: 0;
    width: 100%;
}

.action-button {
    display: flex;
    flex-direction: row;
    align-items: center;
    justify-content: center;
    gap: 4px;
    padding: 4px;
    border-radius: 4px;
    font-size: 14px;
    transition: all 0.3s;
    min-width: 100px;
    height: 40px;
    border: 1px solid rgba(0, 0, 0, 0.5);
}

.action-button:hover {
    background-color: rgba(0, 0, 0, 0.1);
}

.post-button {
    background-color: #000;
    color: #fff;
    border: 1px solid #000;
}

.post-button:hover {
    background-color: #333;
    border-color: #333;
}

.view-button {
    background-color: #fff;
    color: #000;
    border: 1px solid #000;
}

.see_all {
    cursor: pointer;
}

.see_all:hover {
    color: rgb(16, 137, 16) !important;
}

.view-button:hover {
    background-color: rgb(245, 245, 245);
    border-color: rgb(16, 137, 16);
    color: rgb(16, 137, 16);
}

.rounded-button {
    border-radius: 9999px;
}

button {
    backdrop-filter: blur(8px);
    -webkit-backdrop-filter: blur(8px);
}

button:hover {
    transform: translateY(-2px);
}
</style>