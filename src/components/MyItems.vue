<template>
    <div class="fixed inset-0 flex items-center justify-center bg-black/50" style="z-index: 999;">
        <div class="w-[70%] h-[70%] bg-white rounded-lg shadow-2xl overflow-hidden">
            <div class="h-full flex flex-col">
                <!-- 头部 -->
                <div class="p-4 flex justify-between items-center bg-css">
                    <h2 class="text-white text-xl font-bold">我的商品列表</h2>
                    <button class="text-white hover:text-gray-200" @click="$emit('close')">
                        <el-icon>
                            <CloseBold />
                        </el-icon>
                    </button>
                </div>
                <!-- 内容区 -->
                <el-empty v-if="myItems.length === 0" description="暂无闲置商品" />
                <div class="flex-1 overflow-auto custom-scrollbar p-4">
                    <div class="grid gap-4">
                        <div v-for="item in myItems" :key="item.id"
                            class="bg-white rounded-lg p-3 shadow-custom flex items-center gap-4 border-l-4" :class="{
                                'border-emerald-500': item.status === 'ACTIVE',
                                'border-gray-300': item.status === 'DISCONTINUED'
                            }">
                            <img :src="item.image" :alt="item.name"
                                class="w-24 h-24 rounded-lg object-cover object-top" />
                            <div class="flex-1 min-w-0">
                                <div class="flex items-center gap-2">
                                    <h3 class="font-bold text-gray-800 truncate">{{ item.name }}</h3>
                                    <span class="px-2 py-1 text-xs rounded-full" :class="statusClass(item.status)">
                                        {{ item.status === 'ACTIVE' ? '已上架' : 'DISCONTINUED' ? '已下架' : '已下架' }}
                                    </span>
                                </div>
                                <div class="mt-1 flex items-center gap-3">
                                    <span class="text-[#40a070] font-bold">¥{{ item.currentPrice }}</span>
                                    <span class="text-gray-400 line-through text-sm">¥{{ item.originalPrice }}</span>
                                    <span class="text-xs px-2 py-0.5 rounded-full bg-[#15231b]/10 text-[#15231b]">{{
                                        conditions[item.condition] }}</span>
                                    <span class="text-xs px-2 py-0.5 rounded-full bg-[#40a070]/10 text-[#40a070]">{{
                                        item.category }}</span>
                                </div>
                            </div>
                            <div class="flex items-center gap-2">
                                <button
                                    class="flex items-center !rounded-button whitespace-nowrap px-3 py-1.5 text-sm bg-emerald-600 text-white hover:bg-emerald-700 transition-colors duration-200"
                                    @click="handleEdit(item)">
                                    <el-icon>
                                        <Edit />
                                    </el-icon>编辑
                                </button>
                                <button
                                    class="flex items-center !rounded-button whitespace-nowrap px-3 py-1.5 text-sm border border-gray-700 text-gray-700 hover:bg-gray-700 hover:text-white transition-colors duration-200"
                                    @click="handleToggleStatus(item)"
                                    :disabled="item.status === 'SOLD'">
                                    <el-icon>
                                        <Open />
                                    </el-icon>
                                    {{ item.status === 'ACTIVE' ? '下架' : item.status === 'DISCONTINUED' ? '上架' : '已售出' }}
                                </button>
                                <el-popconfirm title="确定要删除该商品吗？" confirm-button-text="删除" cancel-button-text="取消"
                                    confirm-button-type="danger" :teleported="false" @confirm="handleDelete(item)"
                                    width="220">
                                    <template #reference>
                                        <button
                                            class="flex items-center !rounded-button whitespace-nowrap px-3 py-1.5 text-sm border border-red-500 text-red-500 hover:bg-red-500 hover:text-white transition-colors duration-200">
                                            <el-icon>
                                                <Delete />
                                            </el-icon>删除
                                        </button>
                                    </template>
                                </el-popconfirm>
                            </div>
                        </div>
                    </div>
                </div>
                <!-- 分页 -->
                <div class="p-4 border-t flex items-center justify-between bg-gray-50">
                    <div class="text-sm text-gray-600">
                        共 <span class="text-[#40a070] font-medium">{{ total }}</span> 条记录
                    </div>
                    <div class="flex items-center gap-2">
                        <button class="flex items-center !rounded-button px-3 py-1.5 text-sm border"
                            :class="[currentPage === 1 ? 'border-gray-200 text-gray-400 cursor-not-allowed' : 'border-[#40a070] text-[#40a070] hover:bg-[#40a070] hover:text-white']"
                            :disabled="currentPage === 1" @click="handlePageChange(currentPage - 1)">
                            <el-icon>
                                <ArrowLeftBold />
                            </el-icon>上一页
                        </button>
                        <div class="flex items-center gap-1">
                            <button v-for="page in displayPages" :key="page"
                                class="!rounded-button min-w-[32px] h-8 flex items-center justify-center text-sm"
                                :class="[currentPage === page ? 'bg-[#40a070] text-white' : 'border border-[#40a070] text-[#40a070] hover:bg-[#40a070] hover:text-white']"
                                @click="handlePageChange(page)">
                                {{ page }}
                            </button>
                        </div>
                        <button class="flex items-center !rounded-button px-3 py-1.5 text-sm border"
                            :class="[currentPage === totalPages ? 'border-gray-200 text-gray-400 cursor-not-allowed' : 'border-[#40a070] text-[#40a070] hover:bg-[#40a070] hover:text-white']"
                            :disabled="currentPage === totalPages" @click="handlePageChange(currentPage + 1)">
                            下一页<el-icon>
                                <ArrowRightBold />
                            </el-icon>
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <PostItem v-if="showEditDialog" :edit-mode="true" :item-data="{
        id: editingItem?.id,
        name: editingItem?.name,
        description: editingItem?.description,
        currentPrice: editingItem?.currentPrice,
        originalPrice: editingItem?.originalPrice,
        imageUrl: editingItem?.image,
        condition: editingItem?.condition,
        category: editingItem?.category,
        type: editingItem?.type,
        status: editingItem?.status
    }" @close="closeEditDialog" @submit="handleEditSubmit" @refresh="fetchMyItems" />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { CloseBold, Edit, Open, Delete, ArrowLeftBold, ArrowRightBold } from '@element-plus/icons-vue'
import PostItem from './PostItem.vue';
import request from '@/utils/request';
import { ElMessage, } from 'element-plus';

const conditions = {
    'new': '全新',
    'almost_new': '九成新',
    'good': '八成新',
    'may_good': '七成新',
    'others': '其他'
};

const showEditDialog = ref(false);
const editingItem = ref(null);
const loading = ref(false);
const myItems = ref([]);

const emit = defineEmits(['close']);

const fetchMyItems = async () => {
    const token = localStorage.getItem('token')
    if (token == null) {
        ElMessage.warning('请先登录');
        emit('close');
        return;
    }
    try {
        loading.value = true;
        const response = await request.get('/second-hand-products/my-products', {
            params: {
                page: currentPage.value - 1,
                size: pageSize
            }
        });
        if (response.code === 200) {
            myItems.value = response.data.content.map(item => ({
                id: item.id,
                image: item.imageUrl,
                name: item.name,
                description: item.description,
                currentPrice: item.price,
                originalPrice: item.oldPrice,
                type: {
                    id: item.type.id,
                    name: item.type.name
                },
                category: item.type?.name,
                condition: item.condition.toLowerCase(),
                status: item.status
            }));
            total.value = response.data.totalElements;
        } else {
            ElMessage.error(response.message || '获取商品列表失败');
        }
    } catch (error) {
        ElMessage.error(error.message || '获取商品列表失败');
    } finally {
        loading.value = false;
    }
};

const statusClass = (status) => {
    return status === 'ACTIVE'
        ? 'bg-emerald-50 text-emerald-600 border border-emerald-200'
        : 'bg-gray-50 text-gray-500 border border-gray-200';
};

const handleEdit = (item) => {
    editingItem.value = {
        id: item.id,
        name: item.name,
        description: item.description,
        currentPrice: item.currentPrice,
        originalPrice: item.originalPrice,
        image: item.image,
        condition: item.condition,
        category: item.category,
        type: item.type,
        status: item.status
    };
    showEditDialog.value = true;
};

const closeEditDialog = () => {
    showEditDialog.value = false;
    editingItem.value = null;
};

const handleDelete = async (item) => {
    try {
        const response = await request.delete(`/second-hand-products/${item.id}`);
        if (response.code === 200) {
            ElMessage.success('商品已成功删除');
            fetchMyItems();
        } else {
            ElMessage.error(response.message || '删除失败');
        }
    } catch (error) {
        ElMessage.error(error.message || '删除失败');
    }
};

const handleToggleStatus = async (item) => {
    if (item.status === 'SOLD') {
        ElMessage.warning('已售出的商品无法更改状态');
        return;
    }
    
    try {
        const response = await request.put(`/second-hand-products/${item.id}/status`);
        if (response.code === 200) {
            ElMessage.success('商品状态已更新');
            fetchMyItems();
        } else {
            ElMessage.error(response.message || '状态更新失败');
        }
    } catch (error) {
        ElMessage.error(error.message || '状态更新失败');
    }
};

const handleEditSubmit = async (formData) => {
    if (editingItem.value) {
        try {
            const response = await request.put(`/second-hand-products/${editingItem.value.id}`, formData);
            if (response.code === 200) {
                fetchMyItems();
            } else {
                ElMessage.error(response.message || '更新失败');
            }
        } catch (error) {
            ElMessage.error(error.message || '更新失败');
        }
    }
    showEditDialog.value = false;
    editingItem.value = null;
};

//分页相关的数据
const currentPage = ref(1);
const pageSize = 3;
const total = ref(12);
const totalPages = computed(() => Math.ceil(total.value / pageSize));

// 计算要显示的页码
const displayPages = computed(() => {
    const pages = [];
    const maxPages = 5; // 最多显示5个页码
    let start = Math.max(1, currentPage.value - Math.floor(maxPages / 2));
    let end = Math.min(totalPages.value, start + maxPages - 1);

    if (end - start + 1 < maxPages) {
        start = Math.max(1, end - maxPages + 1);
    }

    for (let i = start; i <= end; i++) {
        pages.push(i);
    }
    return pages;
});

const handlePageChange = (page) => {
    if (page >= 1 && page <= totalPages.value) {
        currentPage.value = page;
        fetchMyItems();
    }
};

// 组件挂载时获取数据
onMounted(() => {
    fetchMyItems();
});
</script>

<style scoped>
.shadow-custom {
    box-shadow: 0 4px 6px -1px rgba(64, 160, 112, 0.1), 0 2px 4px -1px rgba(21, 35, 27, 0.06);
}

.custom-scrollbar::-webkit-scrollbar {
    width: 6px;
}

.custom-scrollbar::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
}

.custom-scrollbar::-webkit-scrollbar-thumb {
    background: #40a070;
    border-radius: 3px;
}

.custom-scrollbar::-webkit-scrollbar-thumb:hover {
    background: #15231b;
}

.bg-css {
    background: #000000;
    /* fallback for old browsers */
    background: -webkit-linear-gradient(to right, #434343, #000000);
    /* Chrome 10-25, Safari 5.1-6 */
    background: linear-gradient(to right, #434343, #000000);
    /* W3C, IE 10+/ Edge, Firefox 16+, Chrome 26+, Opera 12+, Safari 7+ */

}

.loading-placeholder {
    padding: 20px;
    width: 100%;
}

.el-popconfirm__action {
    margin-top: 8px;
}

.el-popconfirm__action .el-button--primary {
    background-color: var(--el-color-danger);
    border-color: var(--el-color-danger);
}

.el-popconfirm__action .el-button--primary:hover {
    background-color: var(--el-color-danger-light-3);
    border-color: var(--el-color-danger-light-3);
}
</style>
