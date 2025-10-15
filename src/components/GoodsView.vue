<template>
  <el-row :gutter="12">
    <el-col :span="3" v-for="(item, index) in goodsList" :key="index" class="show_part_goods"
      style="padding:6px 6px 1.5vh 6px;border-radius: 8px;border: solid 1px #b9dec9;">
      <div style="position: relative; height:30%; border-radius: 12px;">
        <div class="addbtn" @mouseenter="item.showText = true" @mouseleave="item.showText = false">
          <template v-if="item.productType === 'SECOND_HAND'">
            <template v-if="getCartQuantity(item.productId, item.productType) > 0">
              <el-text class="addbtn_text" @click.stop="removeFromCart(item)">删除</el-text>
            </template>
            <template v-else>
              <el-image class="addbtn_img" v-show="!item.showText" :src="require('./images/add.png')" />
              <el-text class="addbtn_text" v-show="item.showText" @click.stop="addToCart(item)">加购物车</el-text>
            </template>
          </template>
          <template v-else>
            <template v-if="getCartQuantity(item.productId, item.productType) > 0">
              <div class="quantity-control">
                <el-icon size="20px" style="color:white;cursor:pointer;" @click.stop="handleDecrease(item)">
                  <RemoveFilled />
                </el-icon>
                <el-text class="quantity-text">
                  {{ getCartQuantity(item.productId, item.productType) }}
                </el-text>
                <el-icon size="20px" style="color:white;cursor:pointer;" @click.stop="increaseQuantity(item)">
                  <CirclePlusFilled />
                </el-icon>
              </div>
            </template>
            <template v-else>
              <el-image class="addbtn_img" v-show="!item.showText" :src="require('./images/add.png')" />
              <el-text class="addbtn_text" v-show="item.showText" @click.stop="addToCart(item)">加购物车</el-text>
            </template>
          </template>
        </div>
        <el-image class="show_part_goods_img" @mouseenter="item.showText = true" @mouseleave="item.showText = false"
          :src="item.img" fit="cover" />
        <LineView dir="row" jus="flex-start" ali="center" gap="4px" height="" width="" margin="" padding="0 0 0 8px">
          <el-text style="color: rgb(16, 137, 16); font-size: 17px;  font-family: 'A';" tag="b">{{
            '￥' + item.price + '元' }}</el-text>
          <TextView v-if="item.oldPrice !== undefined" size="10px" color="rgba(36, 37, 41,0.8)" weight="bold" family="A"
            decoration="line-through" decorationColor="rgba(36, 37, 41,0.8)" decorationStyle="solid" margin="4px 0 0 0">
            {{ item.oldPrice + '元' }}
          </TextView>
        </LineView>
        <LineView dir="row" jus="flex-start" ali="center" width="" margin="">
          <TextView size="15px" color="rgb(36, 37, 41)" width="100%" weight="bold" family="A" margin="0 0 0 4px"
            :title="item.title">{{
              item.title }}
          </TextView>
        </LineView>

        <LineView dir="row" jus="flex-start" ali="center" gap="4px" width="" margin="">
          <TextView v-if="item.description !== undefined" size="10px" color="#696969" family="A"
            :title="item.description">
            {{
              item.description }}
          </TextView>
        </LineView>
        <LineView dir="row" jus="space-between" ali="center" gap="" width="100%" margin="">
          <LineView dir="row" jus="flex-start" ali="center" width="" flex="1">
            <el-image class="remain_img" :src="require('./images/remain.png')" />
            <TextView size="11px" color="#223e36" weight="bold" family="A" margin="" padding="" title=""> {{
              item.sale }}</TextView>
          </LineView>
          <LineView dir="row" jus="flex-end" ali="center" width="" flex="1">
            <TextView v-if="item.oldLevel !== undefined" size="10px" color="#108910" textAlign="center" width="30px"
              family="A" style="border: 1px solid #108910;border-radius: 24px;padding: 0 4px;">
              {{ item.oldLevel }}</TextView>
          </LineView>
        </LineView>
      </div>
    </el-col>
  </el-row>
</template>

<script>
import { reactive } from 'vue'
import TextView from './TextView.vue'
import LineView from './LineView.vue'
import increase from './images/increase.png'
import decrease from './images/decrease.png'
import { CirclePlusFilled, RemoveFilled, } from '@element-plus/icons-vue'
import { ElMessage, } from 'element-plus';
import request from '@/utils/request'

// 创建全局购物车数量状态
const globalCartQuantities = reactive({})

export default {
  name: 'GoodsView',
  components: {
    TextView,
    LineView,
    RemoveFilled,
    CirclePlusFilled
  },
  props: {
    goodsList: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      cartQuantities: globalCartQuantities, // 使用全局状态
      decrease,
      increase
    }
  },
  methods: {
    getCartQuantity(productId, productType) {
      if (productType === 'SECOND_HAND') {
        return globalCartQuantities[`${productId}-SECOND_HAND`] ? 1 : 0
      }
      return globalCartQuantities[productId] || 0
    },
    refreshCartQuantity(productId, productType) {
      this.$nextTick(() => {
        this.$eventBus.emit('getCartQuantity', {
          productId,
          productType,
          callback: (quantity) => {
            if (quantity === 0) {
              delete globalCartQuantities[productType === 'SECOND_HAND' ? `${productId}-SECOND_HAND` : productId]
            } else {
              globalCartQuantities[productType === 'SECOND_HAND' ? `${productId}-SECOND_HAND` : productId] = quantity
            }
          }
        })
      })
    },
    removeFromCart(product) {
      // 添加更详细的调试日志
      console.log('=== removeFromCart Debug ===');
      console.log('Method called');
      console.log('Product:', product);
      console.log('Product ID:', product?.productId);
      console.log('Product Type:', product?.productType);

      if (!product || !product.productId) {
        console.error('Invalid product data');
        ElMessage.error('删除失败：无效的商品数据');
        return;
      }

      const cartProduct = {
        productId: product.productId,
        productType: product.productType || 'NORMAL',
        quantity: 0
      }

      console.log('Sending request with:', cartProduct);

      // 添加请求前的状态检查
      console.log('Current cart quantities:', globalCartQuantities);
      console.log('Token:', localStorage.getItem('token'));

      request.post('/cart/add', cartProduct)
        .then(response => {
          console.log('Remove response:', response);
          if (response.code === 200) {
            const key = product.productType === 'SECOND_HAND' ?
              `${product.productId}-SECOND_HAND` :
              product.productId;

            console.log('Removing key from globalCartQuantities:', key);
            delete globalCartQuantities[key];
            console.log('Updated globalCartQuantities:', globalCartQuantities);

            this.$eventBus.emit('cartQuantityChanged', {
              productId: product.productId,
              quantity: 0,
              productType: product.productType
            });

            this.$eventBus.emit('updateCartItemQuantity',
              product.productId,
              0,
              product.productType
            );

            ElMessage.success('删除成功');
          }
        })
        .catch(error => {
          console.error('删除购物车失败:', error);
          console.error('Error details:', {
            message: error.message,
            response: error.response,
            config: error.config
          });
          ElMessage.error(error.message || '删除失败');
        });
    },
    addToCart(product) {
      const token = localStorage.getItem('token')
      if (token == null) {
        ElMessage.warning('请先登录');
        return;
      }

      const cartProduct = {
        productId: product.productId,
        productType: product.productType || 'NORMAL',
        quantity: 1
      }

      request.post('/cart/add', cartProduct)
        .then(response => {
          if (response.code === 200) {
            globalCartQuantities[product.productId] = 1;
            this.$eventBus.emit('cartQuantityChanged', {
              productId: product.productId,
              quantity: 1,
              productType: product.productType
            });
          }
        })
        .catch(error => {
          console.error('添加购物车失败:', error);
          ElMessage.error(error.message || '添加失败');
        });
    },
    increaseQuantity(product) {
      if (product.productType === 'SECOND_HAND') return

      const currentQuantity = this.getCartQuantity(product.productId, product.productType || 'NORMAL')
      const newQuantity = currentQuantity + 1

      // 构造请求数据
      const cartProduct = {
        productId: product.productId,
        productType: product.productType || 'NORMAL',
        quantity: newQuantity
      }

      // 发送请求到后端
      request.post('/cart/add', cartProduct)
        .then(response => {
          if (response.code === 200) {
            globalCartQuantities[product.productId] = newQuantity

            // 通知其他组件
            this.$eventBus.emit('cartQuantityChanged', {
              productId: product.productId,
              quantity: newQuantity,
              productType: product.productType
            })

            // 更新购物车组件
            this.$eventBus.emit('updateCartItemQuantity',
              product.productId,
              newQuantity,
              product.productType || 'NORMAL'
            )
          }
        })
        .catch(error => {
          console.error('更新购物车失败:', error)
          ElMessage.error(error.message || '更新失败')
        })
    },
    decreaseQuantity(product) {
      if (product.productType === 'SECOND_HAND') {
        this.removeFromCart(product)
        return
      }

      const currentQuantity = this.getCartQuantity(product.productId, product.productType || 'NORMAL')
      if (currentQuantity > 0) {
        const newQuantity = currentQuantity - 1

        // 构造请求数据
        const cartProduct = {
          productId: product.productId,
          productType: product.productType || 'NORMAL',
          quantity: newQuantity
        }

        // 发送请求到后端
        request.post('/cart/add', cartProduct)
          .then(response => {
            if (response.code === 200) {
              if (newQuantity === 0) {
                delete globalCartQuantities[product.productId]
              } else {
                globalCartQuantities[product.productId] = newQuantity
              }

              // 通知其他组件
              this.$eventBus.emit('cartQuantityChanged', {
                productId: product.productId,
                quantity: newQuantity,
                productType: product.productType
              })

              // 更新购物车组件
              this.$eventBus.emit('updateCartItemQuantity',
                product.productId,
                newQuantity,
                product.productType || 'NORMAL'
              )
            }
          })
          .catch(error => {
            console.error('更新购物车失败:', error)
            ElMessage.error(error.message || '更新失败')
          })
      }
    },
    initializeCartQuantities() {
      if (this.goodsList && this.goodsList.length) {
        this.goodsList.forEach(item => {
          if (item.productId) {
            this.refreshCartQuantity(item.productId, item.productType || 'NORMAL')
          }
        })
      }
    },
    transformProduct(product) {
      let imageUrl = product.imageUrl
      if (imageUrl && !imageUrl.startsWith('http')) {
        imageUrl = `http://localhost:8081${imageUrl.startsWith('/') ? '' : '/'}${imageUrl}`
      }

      return Object.assign({}, {
        productId: product.id,
        productType: product.type || 'NORMAL',
        img: imageUrl,
        price: product.price,
        title: product.name,
        description: product.description,
        sale: `${product.status === 'ACTIVE' ? '充足' : '不足'}`,
        showText: false
      })
    },
    handleDecrease(item) {
      const currentQuantity = this.getCartQuantity(item.productId, item.productType);
      if (currentQuantity === 1) {
        this.removeFromCart(item);
      } else {
        this.decreaseQuantity(item);
      }
    },
    async handleSecondHandDelete(item) {
      try {
        const response = await request.delete(`/cart/remove/${item.id}`);
        console.log('Remove response:', response);

        if (response.code === 200) {
          // 找到被删除的商品
          const item = this.cartItems.find(item => item.id === item.id);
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
        }
      } catch (error) {
        console.error('Remove from cart failed:', error);
        ElMessage.error('移除商品失败');
      }
    }
  },
  mounted() {
    this.initializeCartQuantities()

    this.$eventBus.on('cartQuantityChanged', ({ productId, quantity, productType }) => {
      if (productId) {
        const key = productType === 'SECOND_HAND' ? `${productId}-SECOND_HAND` : productId
        if (quantity === 0) {
          delete globalCartQuantities[key]
        } else {
          globalCartQuantities[key] = quantity
        }
      }
    })
  },
  unmounted() {
    this.$eventBus.off('cartQuantityChanged')
  }
}
</script>

<style scoped>
.addbtn {
  padding: 3px 8px;
  background-color: rgb(16, 137, 16);
  position: absolute;
  right: 2px;
  top: 2px;
  z-index: 1;
  border-radius: 24px;
  gap: 2px;
  display: flex;
  flex-direction: row;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s;
}

.addbtn_img {
  width: 15px;
  height: 15px;
}

.addbtn_text {
  color: white;
  font-size: 16px;
}

.quantity-control {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 8px;
}

.control-btn {
  color: white;
  font-size: 18px;
  border-radius: 50px;
  padding: 0 4px;
}

.control-btn:hover {
  opacity: 0.5;
}

.quantity-text {
  color: white;
  font-size: 16px;
  min-width: 20px;
  text-align: center;
  margin-left: 4px;
}

.show_part_goods_img {
  height: 20vh;
  width: 100%;
  border-radius: 4px;
}

.el-col {
  transition: all 0.3s ease;
}

.el-col:hover {
  transform: translateY(-5px);
  box-shadow: rgba(0, 0, 0, 0.07) 0px 1px 2px, rgba(0, 0, 0, 0.07) 0px 2px 4px, rgba(0, 0, 0, 0.07) 0px 4px 8px, rgba(0, 0, 0, 0.07) 0px 8px 16px, rgba(0, 0, 0, 0.07) 0px 16px 32px, rgba(0, 0, 0, 0.07) 0px 32px 64px;
}

.remain_img {
  width: 15px;
  height: 15px;
}
</style>