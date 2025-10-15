<template>
    <el-container>
        <!-- 顶部导航 -->
        <el-header style="padding: 0;">
            <HeaderView />
        </el-header>

        <!-- 分类选择 - 固定在左上角 -->
        <div class="absolute left-4 top-20">
            <div class="custom-select-wrapper">
                <el-select v-model="currentType" @change="changeProductType" class="custom-select"
                    popper-class="custom-select-dropdown">
                    <template #prefix>
                        <el-icon class="select-prefix-icon">
                            <component :is="getTypeIcon(currentType)" />
                        </el-icon>
                    </template>
                    <el-option v-for="type in productTypes" :key="type.value" :label="type.label" :value="type.value">
                        <div class="flex items-center gap-2">
                            <el-icon :size="14" class="option-icon">
                                <component :is="getTypeIcon(type.value)" />
                            </el-icon>
                            <span class="option-label">{{ type.label }}</span>
                            <div v-if="type.count" class="option-count">{{ type.count }}</div>
                        </div>
                    </el-option>
                </el-select>
            </div>
        </div>

        <!-- 搜索结果区域 - 居中显示 -->

        <div class="flex-1 max-w-7xl mx-[14%] py-6 flex flex-col">
            <!-- 加载状态 -->
            <el-loading style="margin-top: 14vh;" v-if="loading" description="暂无数据" />

            <!-- 空状态 -->
            <el-empty style="margin-top: 14vh;" v-else-if="!productList.length" description="暂无数据" />
            <!-- 商品列表 -->
            <div v-if="productList.length > 0" class="product-list">
                <div v-for="product in productList" :key="product.productId" class="product-item">
                    <!-- 图片容器：固定宽高比 -->
                    <div class="product-image-wrapper">
                        <img :src="product.img" class="product-image" alt="商品图片" />
                        <div class="product-type-tag">
                            {{ product.typeName }}
                        </div>
                    </div>
                    <!-- 商品信息：固定高度 -->
                    <LineView dir="column" gap="4px" class="product-info" padding="0 0 10px 0">
                        <LineView dir="row" width="100%" jus="space-between" padding="4px 6px 0 6px">
                            <TextView size="14px" family="A" class="product-title" :title="product.title">{{
                                product.title }}
                            </TextView>
                            <TextView v-if="product.productType == 'SECOND_HAND'" size="10px" color="#108910"
                                textAlign="center" width="35px" family="A"
                                style="border: 1px solid #108910;border-radius: 24px;padding: 0 4px;">
                                {{ product.condition }}</TextView>
                        </LineView>
                        <TextView size="11px" family="A" color="#666" width="90%" padding="0 6px"
                            :title="product.description" class="product-desc">{{
                                product.description }}
                        </TextView>
                        <LineView dir="row" width="100%" jus="space-between" padding="0 6px" class="product-bottom">
                            <TextView size="14px" weight="bold" family="A" color="#108910" class="product-price">¥{{
                                product.price.toFixed(2)
                                }}
                            </TextView>
                            <!-- 购物车按钮 -->
                            <div v-if="getCartQuantity(product.productId, product.productType) === 0" @click="addToCart(product)"
                                class="add-cart-btn">
                                加入购物车
                            </div>
                            <div v-else class="quantity-control">
                                <!-- 根据商品类型显示不同的控制按钮 -->
                                <template v-if="product.productType === 'SECOND_HAND'">
                                    <div class="add-cart-btn" @click="removeFromCart(product)">删除</div>
                                </template>
                                <template v-else>
                                    <el-icon class="cursor-pointer" @click="decreaseQuantity(product)">
                                        <RemoveFilled />
                                    </el-icon>
                                    <span class="quantity-text">{{ getCartQuantity(product.productId, product.productType) }}</span>
                                    <el-icon class="cursor-pointer" @click="increaseQuantity(product)">
                                        <CirclePlusFilled />
                                    </el-icon>
                                </template>
                            </div>
                        </LineView>
                    </LineView>
                </div>
            </div>

            <!-- 分页 -->
            <div v-if="productList.length > 0" class="flex justify-center mt-8 page-container">
                <div class="flex items-center gap-2 p-1 r-1" style="background-color: white;">
                    <button
                        class="w-10 h-10 flex items-center justify-center border border-gray-200 rounded-lg hover:border-green-600 hover:text-green-600 !rounded-button whitespace-nowrap"
                        :disabled="currentPage === 1" @click="currentPage--">
                        <el-icon>
                            <ArrowLeftBold />
                        </el-icon>
                    </button>
                    <button v-for="page in totalPages" :key="page" :class="[
                        'w-10 h-10 flex items-center justify-center border rounded-lg !rounded-button whitespace-nowrap',
                        currentPage === page ? 'border-green-600 bg-green-600 text-white' : 'border-gray-200 hover:border-green-600 hover:text-green-600'
                    ]" @click="currentPage = page">
                        {{ page }}
                    </button>
                    <button
                        class="w-10 h-10 flex items-center justify-center border border-gray-200 rounded-lg hover:border-green-600 hover:text-green-600 !rounded-button whitespace-nowrap"
                        :disabled="currentPage === totalPages" @click="currentPage++">
                        <el-icon>
                            <ArrowRightBold />
                        </el-icon>
                    </button>
                </div>
            </div>
        </div>
    </el-container>
</template>

<script>
import { ElEmpty, ElLoading } from 'element-plus'
import request from '@/utils/request'
import { ArrowLeftBold, ArrowRightBold, Search, CirclePlusFilled, RemoveFilled, Shop, Trophy } from '@element-plus/icons-vue'
import { ElMessage, } from 'element-plus';
import { reactive } from 'vue'

// 使用相同的全局购物车数量状态
const globalCartQuantities = reactive({})

export default {
    name: 'SearchResults',
    components: {
        ElEmpty,
        ElLoading,
        CirclePlusFilled,
        RemoveFilled,
        Shop,
        Trophy
    },
    data() {
        return {
            productList: [],
            loading: false,
            currentPage: 1,
            totalPages: 1,
            ArrowLeftBold,
            ArrowRightBold,
            Search,
            cartQuantities: globalCartQuantities,
            productType: '',
            searchApi: '/products/search',
            productTypes: [
                { label: '普通商品', value: 'NORMAL', count: 0 },
                { label: '闲置商品', value: 'SECOND_HAND', count: 0 }
            ],
            currentType: 'NORMAL'
        }
    },
    created() {
        // 获取购物车数量
        request.get('/cart/items').then(response => {
            if (response.code === 200) {
                const cartItems = response.data
                cartItems.forEach(item => {
                    // 不需要类型判断，直接设置数量
                    globalCartQuantities[item.productId] = item.quantity
                })
                this.$forceUpdate()
            }
        }).catch(error => {
            console.error('获取购物车数据失败:', error)
        })
    },
    methods: {
        // 修改 transformProduct 方法
        transformProduct(product) {
            return {
                productId: product.id,
                productType: this.currentType,
                img: product.imageUrl,
                title: product.name,
                price: product.price,
                description: product.description,
                sale: '库存充足',
                typeName: product.typeName,
                condition: product.condition == 'new' ? '全新' : product.condition == 'almost_new' ? '95新' : product.condition == 'good' ? '85新' : product.condition == 'may_good' ? '75新' : '其他'
            }
        },

        // 修改 fetchProducts 方法
        async fetchProducts() {
            this.loading = true;
            try {
                const response = await request({
                    url: '/auth/search',
                    method: 'get',
                    params: {
                        query: this.$route.query.query,
                        page: this.currentPage - 1,
                        size: 10,
                    }
                });

                if (response.code === 200) {
                    // 更新所有分类的数量
                    this.productTypes.forEach(type => {
                        const typeData = response.data[type.value];
                        type.count = typeData ? typeData.totalElements : 0;
                    });

                    // 找出内容最多的类型
                    let maxCount = 0;
                    let maxType = 'NORMAL'; // 默认类型

                    Object.entries(response.data).forEach(([type, data]) => {
                        const count = data.totalElements; // 使用 totalElements 而不是 content.length
                        if (count > maxCount) {
                            maxCount = count;
                            maxType = type;
                        }
                    });

                    // 只在初始加载时更新类型
                    if (!this.$route.query.type) {
                        this.currentType = maxType;
                        this.productType = maxType;
                    }

                    // 获取当前类型的搜索结果
                    const typeResults = response.data[this.currentType];
                    this.productList = typeResults.content.map(this.transformProduct);
                    this.totalPages = typeResults.totalPages;
                }
            } catch (error) {
                console.error(error);
            } finally {
                this.loading = false;
            }
        },
        // 修改 getCartQuantity 方法
        getCartQuantity(productId, productType) {
            if (productType === 'SECOND_HAND') {
                // 使用特殊的 key 格式
                return globalCartQuantities[`${productId}-SECOND_HAND`] ? 1 : 0
            }
            return globalCartQuantities[productId] || 0
        },
        // 修改 increaseQuantity 方法
        async increaseQuantity(product) {
            const currentQuantity = this.getCartQuantity(product.productId, product.productType)
            const newQuantity = currentQuantity + 1
            
            // 使用与 GoodsView 相同的事件
            this.$eventBus.emit('updateCartItemQuantity', product.productId, newQuantity, product.productType)
            
            this.$nextTick(() => {
                globalCartQuantities[product.productId] = newQuantity
                this.$eventBus.emit('cartQuantityChanged', {
                    productId: product.productId,
                    quantity: newQuantity
                })
            })
        },
        // 修改 decreaseQuantity 方法
        async decreaseQuantity(product) {
            const currentQuantity = this.getCartQuantity(product.productId, product.productType)
            if (currentQuantity > 0) {
                const newQuantity = currentQuantity - 1
                
                // 使用与 GoodsView 相同的事件
                this.$eventBus.emit('updateCartItemQuantity', product.productId, newQuantity, product.productType)
                
                this.$nextTick(() => {
                    if (newQuantity === 0) {
                        delete globalCartQuantities[product.productId]
                    } else {
                        globalCartQuantities[product.productId] = newQuantity
                    }
                    this.$eventBus.emit('cartQuantityChanged', {
                        productId: product.productId,
                        quantity: newQuantity
                    })
                })
            }
        },
        // 修改 addToCart 方法
        async addToCart(product) {
            const token = localStorage.getItem('token')
            if (token == null) {
                ElMessage.warning('请先登录');
                return;
            }

            // 构造购物车商品对象，与 GoodsView 保持一致
            const cartProduct = {
                id: product.productId,
                type: product.productType,
                price: product.price,
                title: product.title,
                img: product.img
            }

            // 使用与 GoodsView 相同的事件
            this.$eventBus.emit('addToCart', cartProduct)
            
            // 更新本地状态
            this.$nextTick(() => {
                // 对于二手商品，使用特殊的 key
                const key = product.productType === 'SECOND_HAND' ? 
                    `${product.productId}-SECOND_HAND` : 
                    product.productId;
                
                globalCartQuantities[key] = 1
                this.$eventBus.emit('cartQuantityChanged', {
                    productId: product.productId,
                    quantity: 1,
                    productType: product.productType
                })
            })
        },
        changeProductType(type) {
            this.currentType = type;
            // 更新路由参数
            this.$router.push({
                query: {
                    ...this.$route.query,
                    type: type
                }
            });
        },
        getTypeIcon(type) {
            const icons = {
                'NORMAL': 'Goods',
                'SECOND_HAND': 'Cherry',
            }
            return icons[type]
        },
        async removeFromCart(product) {
            // 使用与 GoodsView 相同的事件
            this.$eventBus.emit('updateCartItemQuantity', product.productId, 0, product.productType)
            
            this.$nextTick(() => {
                // 对于二手商品，使用特殊的 key
                const key = product.productType === 'SECOND_HAND' ? 
                    `${product.productId}-SECOND_HAND` : 
                    product.productId;
                    
                delete globalCartQuantities[key]
                this.$eventBus.emit('cartQuantityChanged', {
                    productId: product.productId,
                    quantity: 0,
                    productType: product.productType
                })
            })
        }
    },
    watch: {
        // 修改路由监听
        '$route.query': {
            handler(newQuery) {
                if (newQuery.query !== undefined) {
                    this.currentPage = 1
                    this.fetchProducts()
                }
            },
            immediate: true,
            deep: true
        },
    },
    mounted() {
        // 监听购物车数量变化
        this.$eventBus.on('cartQuantityChanged', ({ productId, quantity, productType }) => {
            if (productId) {
                const key = productType === 'SECOND_HAND' ? 
                    `${productId}-SECOND_HAND` : 
                    productId;
                
                if (quantity === 0) {
                    delete globalCartQuantities[key]
                } else {
                    globalCartQuantities[key] = quantity
                }
                // 强制更新视图
                this.$forceUpdate()
            }
        })

        // 修改购物车更新监听
        this.$eventBus.on('cartUpdated', () => {
            // 重新获取购物车数据
            request.get('/cart/items').then(response => {
                if (response.code === 200) {
                    const cartItems = response.data
                    // 清空当前数量
                    Object.keys(globalCartQuantities).forEach(key => {
                        delete globalCartQuantities[key]
                    })
                    // 重新设置数量
                    cartItems.forEach(item => {
                        globalCartQuantities[item.productId] = item.quantity
                    })
                    this.$forceUpdate()
                }
            }).catch(error => {
                console.error('获取购物车数据失败:', error)
            })
        })
    },
    unmounted() {
        this.$eventBus.off('cartQuantityChanged')
        // 记得移除监听
        this.$eventBus.off('cartUpdated')
    }
}
</script>

<style scoped>
.is-loading {
    animation: rotating 2s linear infinite;
}

@keyframes rotating {
    from {
        transform: rotate(0deg);
    }

    to {
        transform: rotate(360deg);
    }
}

.line-clamp-1 {
    display: -webkit-box;
    -webkit-line-clamp: 1;
    -webkit-box-orient: vertical;
    overflow: hidden;
}

.line-clamp-2 {
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}

.procuct-shadow:hover {
    box-shadow: rgba(0, 0, 0, 0.07) 0px 1px 2px, rgba(0, 0, 0, 0.07) 0px 2px 4px, rgba(0, 0, 0, 0.07) 0px 4px 8px, rgba(0, 0, 0, 0.07) 0px 8px 16px, rgba(0, 0, 0, 0.07) 0px 16px 32px, rgba(0, 0, 0, 0.07) 0px 32px 64px;
}

.page-container {
    position: fixed;
    bottom: 0;
    left: 50%;
    transform: translateX(-50%);
}

.custom-shadow {
    box-shadow: rgba(0, 0, 0, 0.07) 0px 1px 2px,
        rgba(0, 0, 0, 0.07) 0px 2px 4px,
        rgba(0, 0, 0, 0.07) 0px 4px 8px,
        rgba(0, 0, 0, 0.07) 0px 8px 16px,
        rgba(0, 0, 0, 0.07) 0px 16px 32px,
        rgba(0, 0, 0, 0.07) 0px 32px 64px;
}

:deep(.el-input__wrapper) {
    background-color: #f3f4f6;
    box-shadow: none !important;
}

:deep(.el-input__wrapper.is-focus) {
    box-shadow: 0 0 0 1px #108910 !important;
}

:deep(.el-input__inner) {
    height: 45px;
    font-size: 14px;
}

:deep(.el-input__prefix-icon) {
    font-size: 18px;
    color: #108910;
}

:deep(.el-input__clear) {
    color: #108910;
}

.custom-search-input {
    width: 100%;
}

/* 添加新的搜索框样式 */
.search-container {
    border: 2px solid transparent;
    background-image: linear-gradient(white, white),
        linear-gradient(90deg, #40a070, #2d7050);
    background-origin: border-box;
    background-clip: padding-box, border-box;
    box-shadow: 0 10px 25px -5px rgba(64, 160, 112, 0.1),
        0 8px 10px -6px rgba(64, 160, 112, 0.1);
    transition: all 0.3s ease;
}

.search-container:focus-within {
    transform: scale(1.02);
    box-shadow: 0 20px 25px -5px rgba(64, 160, 112, 0.15),
        0 8px 10px -6px rgba(64, 160, 112, 0.15);
}

.group:hover .search-container {
    transform: scale(1.01);
}

.search-icon {
    color: #40a070;
    animation: pulse 2s infinite;
}

.search-glow {
    position: absolute;
    top: 0;
    left: -100%;
    width: 50%;
    height: 100%;
    background: linear-gradient(90deg,
            transparent,
            rgba(64, 160, 112, 0.1),
            transparent);
    animation: glow 3s infinite;
}

.search-decoration-left,
.search-decoration-right {
    position: absolute;
    width: 10px;
    height: 10px;
    border-radius: 50%;
    background: #40a070;
    top: 50%;
    transform: translateY(-50%);
    opacity: 0.5;
}

.search-decoration-left {
    left: -20px;
}

.search-decoration-right {
    right: -20px;
}

@keyframes pulse {
    0% {
        opacity: 0.6;
    }

    50% {
        opacity: 1;
    }

    100% {
        opacity: 0.6;
    }
}

@keyframes glow {
    0% {
        left: -100%;
    }

    100% {
        left: 200%;
    }
}

.custom-select-wrapper {
    position: relative;
    width: 140px;
}

.custom-select {
    width: 100%;
}

:deep(.el-input__wrapper) {
    background-color: white;
    border-radius: 20px;
    box-shadow: rgba(50, 50, 93, 0.25) 0px 6px 12px -2px, rgba(0, 0, 0, 0.3) 0px 3px 7px -3px;
    padding: 4px 8px;
    transition: all 0.3s ease;
}

.select-prefix-icon {
    color: #108910;
    margin-right: 4px;
}

:deep(.el-input__inner) {
    font-size: 13px;
}

:deep(.el-select-dropdown__item) {
    padding: 6px 8px;
}

.option-icon {
    color: #108910;
}

.option-label {
    font-size: 13px;
    color: #333;
}

.option-count {
    display: flex;
    align-items: center;
    justify-content: center;
    color: #108910;
    border-radius: 10px;
    font-size: 11px;
    padding: 6px;
    background-color: rgba(16, 137, 16, 0.1);
    height: 18px;
}

:deep(.el-input__suffix) {
    color: #108910;
}

.product-list {
    display: grid;
    grid-template-columns: repeat(6, 1fr);
    gap: 10px;
    margin-bottom: 32px;
    padding: 0 10px;
}

@media (max-width: 1200px) {
    .product-list {
        grid-template-columns: repeat(5, 1fr);
    }
}

@media (max-width: 992px) {
    .product-list {
        grid-template-columns: repeat(4, 1fr);
    }
}

@media (max-width: 768px) {
    .product-list {
        grid-template-columns: repeat(3, 1fr);
    }
}

.product-item {
    background: white;
    border-radius: 6px;
    overflow: hidden;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    transition: all 0.3s ease;
    display: flex;
    flex-direction: column;
    width: 160px;
}

.product-item:hover {
    transform: translateY(-4px);
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.product-image-wrapper {
    position: relative;
    width: 100%;
    padding-top: 100%;
}

.product-image {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.product-type-tag {
    position: absolute;
    top: 4px;
    right: 4px;
    background-color: rgba(16, 137, 16, 0.8);
    color: white;
    padding: 1px 4px;
    border-radius: 12px;
    font-size: 10px;
}

.product-info {
    padding: 6px;
    display: flex;
    flex-direction: column;
    height: 80px;
}

.product-title {
    font-size: 12px;
    font-weight: 500;
    color: #333;
    margin-bottom: 2px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.product-desc {
    font-size: 10px;
    color: #666;
    margin-bottom: 3px;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    overflow: hidden;
    height: 26px;
    line-height: 1.3;
}

.product-bottom {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 3px;
}

.product-price {
    color: #108910;
    font-weight: 500;
    font-size: 12px;
}

.add-cart-btn {
    background: #108910;
    color: white;
    padding: 2px 5px;
    border-radius: 12px;
    font-size: 10px;
    cursor: pointer;
    transition: background-color 0.3s;
}

.add-cart-btn:hover {
    background: #0c6e0c;
}

.quantity-control {
    display: flex;
    align-items: center;
    gap: 4px;
    background: #108910;
    padding: 1px 5px;
    border-radius: 12px;
    color: white;
    min-width: 50px;
    justify-content: center;
}

.quantity-text {
    font-size: 10px;
    min-width: 16px;
    text-align: center;
}

/* 添加删除按钮样式 */
.delete-btn {
    color: white;
    font-size: 12px;
    cursor: pointer;
    padding: 2px 8px;
    border-radius: 12px;
    transition: opacity 0.3s;
}

.delete-btn:hover {
    opacity: 0.8;
}
</style>