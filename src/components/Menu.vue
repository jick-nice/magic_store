<template>
    <div class="menu">
        <div class="menu_box">
            <div class="user">
                <el-image v-if="userInfo.avatar !== undefined" class="user-img" :src="userInfo.avatar" />
                <el-image v-else class="user-img" :src="defaultAvatar" />
                <el-row align="middle">
                    <el-text tag="b" style="color: rgb(0, 0, 0);" size="large">{{ userInfo.username || 'Magic Store'
                    }}</el-text>
                </el-row>
                <el-row align="middle" style="gap:2px">
                    <el-icon color="rgb(48,113,198)" :size="15">
                        <Promotion />
                    </el-icon>
                    <el-text style="color: rgb(48,113,198);" size="small">100% 满意的好商品供您选择!</el-text>
                </el-row>
            </div>
            <div class="user1">
            </div>
            <div class="menu_list">
                <el-row :class="['menu_list_row', index === menuIndex ? 'active' : '']" @click="toMenu(index)"
                    v-for="(item, index) in menuItems" :key="index">
                    <el-image class="menu_icon" :src="index === menuIndex ? item.activeImage : item.image" />
                    <el-text class="menu-text" size="small">{{ item.text }}</el-text>
                </el-row>
            </div>
            <div v-if="showClassificationList" class="menu_classfi_list">
                <el-row justify="start" style="width: 100%;">
                    <el-text tag="b" size="Large">分类</el-text>
                </el-row>
                <div class="menu_box" v-if="$route.path === '/shop'">
                    <el-row v-for="(item, index) in shopList" :key="index"
                        :class="['menu_list_row', index === classfiIndex ? 'active' : '']" @click="toClass(index)">
                        <el-text class="menu-text" size="small">{{ item }}</el-text>
                    </el-row>
                </div>
                <div class="menu_box" v-if="$route.path === '/old'">
                    <el-row v-for="(item, index) in oldList" :key="index"
                        :class="['menu_list_row', index === classfiIndex ? 'active' : '']" @click="toClass(index)">
                        <el-text class="menu-text" size="small">{{ item }}</el-text>
                    </el-row>
                </div>
            </div>
        </div>
    </div>
</template>
<script>
import { Promotion } from '@element-plus/icons-vue'
import shopImage from "./images/shop.png"
import shopActiveImage from "./images/shop-active.png"
import oldImage from "./images/old.png"
import oldActiveImage from "./images/old-active.png"
import missionImage from "./images/mission.png"
import missionActiveImage from "./images/mission-active.png"
import orderImage from "./images/order.png"
import orderActiveImage from "./images/order-active.png"
import magic_store from "./images/magic_store.png"
import request from '@/utils/request'  // 引入封装的请求工具

export default {
    name: 'MenuView',
    components: {
        Promotion,
    },

    data() {
        return {
            menuItems: [
                { text: "校园商城", image: shopImage, activeImage: shopActiveImage, page: '/shop' },
                { text: "闲置交易", image: oldImage, activeImage: oldActiveImage, page: '/old' },
                { text: "悬赏任务", image: missionImage, activeImage: missionActiveImage, page: '/mission' },
                { text: "交易订单", image: orderImage, activeImage: orderActiveImage, page: '/order' },
            ],
            shopList: [],
            oldList: [], // 闲置商品分类
            menuIndex: this.$route.path === '/shop' ? 0 : this.$route.path === '/old' ? 1 : this.$route.path === '/mission' ? 2 : this.$route.path === '/order' ? 3 : 4,
            classfiIndex: null,
            defaultAvatar: magic_store,
            userInfo: {
                username: '',
                avatar: ''
            },
            defaultAddress: null
        }
    },

    methods: {
        // 重置分类选择
        resetClassfiIndex() {
            this.classfiIndex = null;
        },
        // 获取用户信息
        async fetchUserInfo() {
            try {
                const token = localStorage.getItem('token')
                if (!token) {
                    this.userInfo = {
                        username: 'Magic Store',
                        avatar: this.defaultAvatar
                    }
                    return
                }

                const response = await request.get('/user/profile')
                if (response && response.code === 200) {  //状态码检查
                    // 处理头像URL
                    let avatarUrl = this.defaultAvatar
                    if (response && response.avatar) {
                        const avatarPath = response.avatar.startsWith('/') ? response.avatar : '/' + response.avatar
                        avatarUrl = `http://localhost:8081${avatarPath}`
                    }

                    this.userInfo = {
                        username: response?.username || 'Magic Store',  // 使用可选链操作符
                        avatar: avatarUrl
                    }
                } else {
                    throw new Error('获取用户信息失败')
                }
            } catch (error) {
                console.error('获取用户信息失败:', error)
                this.userInfo = {
                    username: 'Magic Store',
                    avatar: this.defaultAvatar
                }
            }
        },
        // 获取默认地址
        async fetchDefaultAddress() {
            try {
                const token = localStorage.getItem('token')
                if (!token) return

                const response = await request.get('/address/default')
                this.defaultAddress = response.data
            } catch (error) {
                console.error('获取默认地址失败:', error)
                this.defaultAddress = null
            }
        },

        // 获取普通商品分类
        async fetchShopTypes() {
            try {
                const response = await request.get('/products/types')
                if (response && response.data && Array.isArray(response.data)) {
                    this.shopList = response.data.map(type => type.name)
                }
            } catch (error) {
                console.error('获取商品分类失败:', error)
            }
        },

        // 获取闲置商品分类
        async fetchSecondHandTypes() {
            try {
                const response = await request.get('/second-hand-products/types')
                if (response && Array.isArray(response.data)) {
                    this.oldList = response.data.map(type => type.name)
                }
            } catch (error) {
                console.error('获取闲置商品分类失败:', error)
            }
        },

        // 其他方法保持不变
        toMenu(index) {
            this.menuIndex = index;
            if (this.$route.path !== this.menuItems[index].page) {
                this.$router.push(this.menuItems[index].page)
            }
        },
        toClass(index) {
            this.classfiIndex = index;
            let category;
            if (this.$route.path === '/old') {
                category = this.oldList[index];
            } else if (this.$route.path === '/shop') {
                category = this.shopList[index];
            }
            this.$emit('category-selected', category);
        }
    },

    async created() {
        // 获取用户信息和默认地址
        await this.fetchUserInfo()
        await this.fetchDefaultAddress()

        // 根据当前路径获取相应的分类
        if (this.$route.path === '/shop') {
            await this.fetchShopTypes()
        } else if (this.$route.path === '/old') {
            await this.fetchSecondHandTypes()
        }

        // 监听重置分类事件
        this.$eventBus.on('resetCategory', () => {
            this.classfiIndex = null;
        });

        // 监听返回到所有分类的事件
        this.$eventBus.on('backToAllCategories', () => {
            this.resetClassfiIndex();
        });

        // 修改登录成功事件监听
        this.$eventBus.on('login-success', () => {
            // 使用 nextTick 确保在 DOM 更新后执行
            this.$nextTick(async () => {
                try {
                    await this.fetchUserInfo();
                    await this.fetchDefaultAddress();
                } catch (error) {
                    console.error('登录后获取用户信息失败:', error);
                }
            });
        });
    },

    unmounted() {
        // 清理所有事件监听
        this.$eventBus.off('resetCategory');
        this.$eventBus.off('backToAllCategories');
        this.$eventBus.off('login-success');
    },

    watch: {
        // 监听路由变化，更新分类列表
        async '$route.path'(newPath) {
            if (newPath === '/shop') {
                await this.fetchShopTypes()
            } else if (newPath === '/old') {
                await this.fetchSecondHandTypes()
            }
            this.classfiIndex = null;
        }
    },

    computed: {
        showClassificationList() {
            return this.$route.path !== '/mission' && this.$route.path !== '/order';
        }
    }
}
</script>

<style scoped>
.menu {
    display: flex;

}

.menu_box {
    width: 36vh;
    padding: 1vh 1vh 0 1vh;
    display: flex;
    flex-direction: column;
    gap: 4px;
}

.user {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 12px;
    gap: 4px;
    border-bottom: solid 1px rgb(234, 234, 234);
    position: fixed;
    width: 34.5vh;
    z-index: 1;
    background-color: white;
}

.user1 {
    height: 156px;
    z-index: -1;
}

.user-img {
    height: 80px;
    width: 80px;
    border-radius: 50%;
    object-fit: cover;
    border: solid 1px rgb(224, 224, 224);
}

.menu_list {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 14px 12px;
    border-bottom: solid 1px rgb(234, 234, 234);
    gap: 4px;
}

.menu_list_row.active {
    display: flex;
    flex-direction: row;
    border-radius: 24px;
    background-color: rgb(36, 37, 41);
    padding: 8px 10px;
    width: 100%;
    align-items: center;
    gap: 8px;
    font-family: 'A';
}

.menu_list_row.active :deep(.menu-text) {
    color: white;
}

.menu_list_row {
    display: flex;
    flex-direction: row;
    border-radius: 8px;
    padding: 8px 10px;
    width: 100%;
    align-items: center;
    gap: 8px;
    font-family: 'A';
}

.menu_list_row :deep(.menu-text) {
    color: rgb(52, 53, 57);
}

.menu_list_row:hover {
    border-radius: 24px;
    background-color: rgba(36, 37, 41, 0.1);
}

.menu_list_row.active:hover {
    border-radius: 24px;
    background-color: rgb(36, 37, 41);
}

.menu_icon {
    height: 20px;
    width: 20px;
}

.menu_classfi_list {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 14px 12px;
    gap: 4px;
}
</style>