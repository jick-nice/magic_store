<template>
  <div class="flex items-center justify-center min-h-screen bg-gray-900/60 fixed inset-0" style="z-index: 999;">
    <div class="w-[70%] h-[70vh] bg-white rounded-lg shadow-2xl overflow-hidden flex">
      <!-- 左侧装饰区域 -->
      <div class="w-1/3 relative overflow-hidden">
        <div class="absolute inset-0">
          <img :src="decorativeImage" alt="装饰图" class="w-full h-full object-cover" />
          <div class="absolute inset-0 bg-gradient-to-r from-[#40a070]/90 to-[#248067]/80"></div>
        </div>
        <div class="relative z-10 p-8 h-full flex flex-col justify-between">
          <h2 class="text-white text-3xl font-bold tracking-wider">商品上架</h2>
          <div class="text-white/90">
            <p class="text-lg mb-4">创造优质交易</p>
            <p class="text-sm">已有 3425 件商品成功上架</p>
          </div>
        </div>
      </div>
      <!-- 右侧表单区域 -->
      <div class="flex-1 p-8 overflow-y-auto custom-scrollbar relative">
        <div class="flex justify-end mb-2">
          <button class=" hover:bg-[#40a070]/10" @click="$emit('close')">
            <el-icon>
              <CloseBold />
            </el-icon>
          </button>
        </div>
        <form @submit.prevent="handleSubmit" class="space-y-6">
          <!-- 图片上传区 -->
          <div
            class="relative group cursor-pointer w-32 h-32 bg-gray-50 rounded-lg border-2 border-dashed border-[#40a070]/50 hover:border-[#40a070] transition-all duration-300 hover:shadow-lg">
            <div v-if="!formData.image"
              class="absolute inset-0 flex flex-col items-center justify-center group-hover:scale-105 transition-transform duration-300"
              @click="$refs.fileInput.click()">
              <div
                class="w-12 h-12 rounded-full bg-[#40a070]/10 flex items-center justify-center group-hover:bg-[#40a070]/20 transition-colors">
                <el-icon class="text-2xl text-[#40a070]">
                  <Upload />
                </el-icon>
              </div>
              <span class="mt-3 text-sm font-medium text-gray-600">上传图片</span>
            </div>
            <!-- 图片预览 -->
            <div v-else class="absolute inset-0">
              <img :src="formData.image" class="w-full h-full object-cover rounded-lg" />
              <div
                class="absolute inset-0 bg-black/50 opacity-0 hover:opacity-100 flex items-center justify-center transition-opacity"
                @click="$refs.fileInput.click()">
                <el-icon class="text-white text-xl">
                  <Upload />
                </el-icon>
              </div>
            </div>
            <!-- 隐藏的文件输入框 -->
            <input ref="fileInput" type="file" class="hidden" @change="handleImageUpload" accept="image/*" />
          </div>
          <!-- 商品名称 -->
          <div class="space-y-2">
            <label class="block text-sm font-medium text-gray-700">商品名称</label>
            <input v-model="formData.name" 
                type="text"
                maxlength="7"
                class="w-full px-4 py-2 rounded-lg border-2 border-gray-200 focus:border-[#40a070] focus:ring-0 transition-colors" />
            <div class="text-right text-sm text-gray-500">{{ formData.name.length }}/10</div>
          </div>
          <!-- 价格区域 -->
          <div class="grid grid-cols-2 gap-4">
            <div class="space-y-2">
              <label class="block text-sm font-medium text-gray-700">现价 (元)</label>
              <input v-model="formData.currentPrice" 
                  type="number"
                  maxlength="6"
                  oninput="if(value.length>6)value=value.slice(0,6)"
                  class="w-full px-4 py-2 rounded-lg border-2 border-gray-200 focus:border-[#40a070] focus:ring-0 transition-colors" />
            </div>
            <div class="space-y-2">
              <label class="block text-sm font-medium text-gray-700">原价 (元)</label>
              <input v-model="formData.originalPrice" 
                  type="number"
                  maxlength="6"
                  oninput="if(value.length>6)value=value.slice(0,6)"
                  class="w-full px-4 py-2 rounded-lg border-2 border-gray-200 focus:border-[#40a070] focus:ring-0 transition-colors" />
            </div>
          </div>
          <!-- 新旧程度和分类 -->
          <div class="grid grid-cols-2 gap-4">
            <div class="space-y-2">
              <label class="block text-sm font-medium text-gray-700">新旧程度</label>
              <div class="relative">
                <button type="button" @click="toggleConditionDropdown"
                  class="w-full px-4 py-2 rounded-lg border-2 border-gray-200 text-left text-sm flex items-center justify-between focus:ring-2 focus:ring-[#40a070] hover:bg-gray-100 transition-colors">
                  {{ formData.condition || '请选择' }}
                  <el-icon class="text-gray-400">
                    <ArrowDown />
                  </el-icon>
                </button>
                <div v-if="showConditionDropdown"
                  class="absolute z-20 w-full mt-1 bg-white rounded-lg shadow-lg border border-gray-100">
                  <div v-for="condition in conditions" :key="condition" @click="selectCondition(condition)"
                    class="px-4 py-2 hover:bg-[#40a070] hover:text-white cursor-pointer text-sm transition-colors">
                    {{ condition }}
                  </div>
                </div>
              </div>
            </div>
            <div class="space-y-2">
              <label class="block text-sm font-medium text-gray-700">商品分类</label>
              <div class="relative">
                <button type="button" @click="toggleCategoryDropdown"
                  class="w-full px-4 py-2 rounded-lg border-2 border-gray-200 text-left text-sm flex items-center justify-between focus:ring-2 focus:ring-[#40a070] hover:bg-gray-100 transition-colors">
                  {{ formData.category || '请选择' }}
                  <el-icon class="text-gray-400">
                    <ArrowDown />
                  </el-icon>
                </button>
                <div v-if="showCategoryDropdown"
                  class="absolute z-20 w-full mt-1 bg-white rounded-lg shadow-lg border border-gray-100">
                  <div v-for="category in categories" :key="category.id" @click="selectCategory(category.name)"
                    class="px-4 py-2 hover:bg-[#40a070] hover:text-white cursor-pointer text-sm transition-colors">
                    {{ category.name }}
                  </div>
                </div>
              </div>
            </div>
          </div>
          <!-- 商品介绍 -->
          <div class="space-y-2">
            <label class="block text-sm font-medium text-gray-700">商品介绍</label>
            <textarea v-model="formData.description" maxlength="30" rows="3"
              class="w-full px-4 py-2 rounded-lg border-2 border-gray-200 focus:border-[#40a070] focus:ring-0 transition-colors resize-none"></textarea>
            <div class="text-right text-sm text-gray-500">{{ (formData.description || '').length }}/30</div>
          </div>
          <!-- 提交按钮 -->
          <button type="submit"
            class="button-css w-full hover:bg-[#248067] text-white py-3 rounded-lg transition-colors duration-300 font-medium focus:outline-none focus:ring-2 focus:ring-[#40a070] focus:ring-offset-2">
            {{ editMode ? '保存' : '发布' }}
          </button>
        </form>
      </div>
    </div>
  </div>
</template>
<script setup>
import { Upload, ArrowDown, CloseBold } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { ref, watch, onMounted } from 'vue'

const props = defineProps({
  editMode: {
    type: Boolean,
    default: false
  },
  itemData: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['close', 'submit', 'refresh'])

const formData = ref({
  image: null,
  name: '',
  currentPrice: '',
  originalPrice: '',
  condition: '',
  category: '',
  description: ''
})

const decorativeImage = ref('https://ai-public.mastergo.com/ai/img_res/cded56ecb04403db557340548c913f14.jpg')
const showConditionDropdown = ref(false)
const showCategoryDropdown = ref(false)
const conditions = ref(['全新', '九成新', '八成新', '七成新', '其他'])
const categories = ref([])
const serverImageUrl = ref(null)
const userInfo = ref(null)

// 监听 itemData 变化
watch(() => props.itemData, (newVal) => {
  if (props.editMode && newVal) {
    formData.value = {
      image: newVal.imageUrl,
      name: newVal.name,
      currentPrice: newVal.currentPrice,
      originalPrice: newVal.originalPrice,
      condition: mapConditionToDisplay(newVal.condition),
      category: newVal.category,
      description: newVal.description || ''
    }
    serverImageUrl.value = newVal.imageUrl
  }
}, { immediate: true, deep: true })

// 获取用户信息
async function fetchUserInfo() {
  const token = localStorage.getItem('token')
  if (token == null) {
    ElMessage.warning('请先登录');
    emit('close');
    return;
  }
  try {
    const response = await request.get('/auth/profile-status')

    userInfo.value = response.user;

  } catch (error) {
    ElMessage.error('获取用户信息失败');
    emit('close');
  }
}

// 处理图片上传
async function handleImageUpload(event) {
  const file = event.target.files[0];
  if (!file) return;

  // 验证文件类型
  if (!['image/jpeg', 'image/png', 'image/gif'].includes(file.type)) {
    ElMessage.warning('请上传 JPG、PNG 或 GIF 格式的图片');
    return;
  }

  // 验证文件大小（限制为 5MB）
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 5MB');
    return;
  }

  // 创建本地预览
  const reader = new FileReader();
  reader.onload = (e) => {
    formData.value.image = e.target.result;
  };
  reader.readAsDataURL(file);

  try {
    const formData = new FormData();
    formData.append('file', file);

    // 使用新的上传接口
    const response = await request.post('/auth/upload-img', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });

    if (response.code === 200) {
      serverImageUrl.value = response.data.url;
      ElMessage.success('图片上传成功');
    } else {
      ElMessage.error(response.message || '图片上传失败');
      formData.value.image = null;
    }
  } catch (error) {
    console.error('Upload error:', error);  // 调试日志
    ElMessage.error('图片上传失败：' + error.message);
    formData.value.image = null;
  }
}

function toggleConditionDropdown() {
  showConditionDropdown.value = !showConditionDropdown.value;
  showCategoryDropdown.value = false;
}

function toggleCategoryDropdown() {
  showCategoryDropdown.value = !showCategoryDropdown.value;
  showConditionDropdown.value = false;
}

function selectCondition(condition) {
  formData.value.condition = condition;
  showConditionDropdown.value = false;
}

function selectCategory(category) {
  formData.value.category = category;
  showCategoryDropdown.value = false;
}

async function fetchCategories() {
  try {
    const response = await request.get('/second-hand-products/types');
    if (response.code === 200) {
      categories.value = response.data.map(type => ({
        id: type.id,
        name: type.name
      }));
    }
  } catch (error) {
    console.error('Fetch categories error:', error);  // 调试日志
    ElMessage.error('获取商品分类失败');
  }
}

function mapConditionToDisplay(condition) {
  const conditionMap = {
    'new': '全新',
    'almost_new': '九成新',
    'good': '八成新',
    'may_good': '七成新',
    'others': '其他'
  };
  return conditionMap[condition] || '其他';
}

async function handleSubmit() {
  if (!validateForm()) return;

  // 检查用户信息
  if (!userInfo.value || !userInfo.value.id) {
    ElMessage.error('请先登录');
    return;
  }

  try {
    const submitData = {
      type: {
        id: categories.value.find(c => c.name === formData.value.category)?.id
      },
      user: {
        id: userInfo.value.id
      },
      name: formData.value.name,
      description: formData.value.description,
      price: Number(formData.value.currentPrice),
      oldPrice: Number(formData.value.originalPrice),
      imageUrl: serverImageUrl.value,
      condition: convertConditionToBackend(formData.value.condition),
      status: props.editMode ? props.itemData.status : 'ACTIVE'
    };
    let response;

    if (props.editMode) {
      // 编辑模式：使用 PUT 请求更新商品
      response = await request.put(`/second-hand-products/${props.itemData.id}`, submitData);
    } else {
      // 新建模式：使用 POST 请求创建商品
      response = await request.post('/second-hand-products', submitData);
    }

    if (response.code === 200) {
      ElMessage.success(props.editMode ? '商品更新成功' : '商品发布成功');
      emit('close');
      // 通知父组件刷新数据
      emit('refresh');
    } else {
      ElMessage.error(response.message || (props.editMode ? '商品更新失败' : '商品发布失败'));
    }
  } catch (error) {
    ElMessage.error((props.editMode ? '商品更新' : '商品发布') + '失败：' + error.message);
  }
}

function convertConditionToBackend(condition) {
  const conditionMap = {
    '全新': 'new',
    '九成新': 'almost_new',
    '八成新': 'good',
    '七成新': 'may_good',
    '其他': 'others'
  };
  return conditionMap[condition] || 'others';
}

function validateForm() {
  if (!formData.value.image) {
    ElMessage.warning('请上传商品图片');
    return false;
  }
  if (!formData.value.name.trim()) {
    ElMessage.warning('请输入商品名称');
    return false;
  }
  if (!formData.value.currentPrice) {
    ElMessage.warning('请输入商品现价');
    return false;
  }
  if (!formData.value.originalPrice) {
    ElMessage.warning('请输入商品原价');
    return false;
  }
  if (!formData.value.condition) {
    ElMessage.warning('请选择商品成色');
    return false;
  }
  if (!formData.value.category) {
    ElMessage.warning('请选择商品分类');
    return false;
  }
  if (!formData.value.description.trim()) {
    ElMessage.warning('请输入商品介绍');
    return false;
  }
  return true;
}

onMounted(() => {
  fetchCategories();
  fetchUserInfo();
})
</script>
<style scoped>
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
  background: #248067;
}

input[type="number"]::-webkit-inner-spin-button,
input[type="number"]::-webkit-outer-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.button-css {
  background: #1f6f5a;
  /* fallback for old browsers */
  background: -webkit-linear-gradient(to right, #1f6f5a, #1ba784);
  /* Chrome 10-25, Safari 5.1-6 */
  background: linear-gradient(to right, #1f6f5a, #1ba784);
  /* W3C, IE 10+/ Edge, Firefox 16+, Chrome 26+, Opera 12+, Safari 7+ */

}
</style>