<!-- 代码已包含 CSS：使用 TailwindCSS , 安装 TailwindCSS 后方可看到布局样式效果 -->
<template>
  <div v-if="visible" class="fixed inset-0 z-[9999] overflow-y-auto">
    <!-- 背景遮罩 -->
    <div class="fixed inset-0 bg-black bg-opacity-50 transition-opacity z-[9999]" @click="$emit('close')"></div>

    <!-- 弹窗内容 -->
    <div class="flex items-start justify-center min-h-screen p-4 relative z-[10000]">
      <div class="w-[60%] bg-white shadow-xl rounded-lg relative overflow-hidden" style="min-height: 50vh;">
        <!-- 装饰元素 -->
        <div class="absolute top-0 left-0 w-full h-2 bg-emerald-500"></div>
        <div class="absolute bottom-0 right-0 w-2 h-full bg-emerald-500"></div>

        <!-- 关闭按钮 -->
        <button @click="$emit('close')"
          class="absolute top-4 right-4 text-gray-400 hover:text-gray-600 transition-colors">
          <el-icon :size="20">
            <Close />
          </el-icon>
        </button>

        <!-- 表单内容 -->
        <div class="p-8">
          <div class="space-y-6">
            <!-- 悬赏图片上传 -->
            <div class="relative h-48 border-2 border-dashed border-emerald-200 rounded-lg overflow-hidden">
              <img v-if="imagePreview" :src="imagePreview" class="w-full h-full object-cover" alt="悬赏任务图片" />
              <div v-else class="absolute inset-0 flex flex-col items-center justify-center text-emerald-500">
                <el-icon :size="30">
                  <Upload />
                </el-icon>
                <span class="text-sm mt-2">点击上传任务图片</span>
              </div>
              <input type="file" class="absolute inset-0 opacity-0 cursor-pointer" accept="image/*"
                @change="handleImageUpload" />
            </div>
            <!-- 表单字段 -->
            <div class="grid grid-cols-2 gap-6">
              <div class="col-span-2 sm:col-span-1">
                <label class="block text-sm font-medium text-gray-700 mb-2">悬赏标题</label>
                <div class="relative">
                  <input v-model="form.title" maxlength="8"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-emerald-500 focus:border-transparent"
                    placeholder="请输入标题（最多8字）" />
                  <span class="absolute right-2 top-2 text-xs text-gray-400">{{ form.title.length }}/8</span>
                </div>
              </div>
              <div class="col-span-2 sm:col-span-1">
                <label class="block text-sm font-medium text-gray-700 mb-2">悬赏金额</label>
                <div class="relative">
                  <input v-model="form.amount" type="number" max="99999999"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-emerald-500 focus:border-transparent"
                    placeholder="请输入金额" />
                  <el-icon class="absolute right-3 top-2 text-emerald-500">
                    <Money />
                  </el-icon>
                </div>
              </div>
              <div class="col-span-2 sm:col-span-1">
                <label class="block text-sm font-medium text-gray-700 mb-2">截止时间</label>
                <div class="relative">
                  <input v-model="form.deadline" type="datetime-local"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-emerald-500 focus:border-transparent" />
                </div>
              </div>
              <div class="col-span-2 sm:col-span-1">
                <label class="block text-sm font-medium text-gray-700 mb-2">任务地点</label>
                <div class="relative">
                  <input v-model="form.location"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-emerald-500 focus:border-transparent"
                    placeholder="请输入任务地点" />
                  <el-icon class="absolute right-3 top-2 text-emerald-500">
                    <Location />
                  </el-icon>
                </div>
              </div>
              <div class="col-span-2 sm:col-span-1">
                <label class="block text-sm font-medium text-gray-700 mb-2">联系方式类型</label>
                <select v-model="form.contactType"
                  class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-emerald-500 focus:border-transparent">
                  <option value="QQ">QQ</option>
                  <option value="WECHAT">微信</option>
                  <option value="EMAIL">邮箱</option>
                  <option value="PHONE">手机</option>
                </select>
              </div>
              <div class="col-span-2 sm:col-span-1">
                <label class="block text-sm font-medium text-gray-700 mb-2">联系方式</label>
                <div class="relative">
                  <input v-model="form.contact"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-emerald-500 focus:border-transparent"
                    :placeholder="getContactPlaceholder()" />
                  <el-icon class="absolute right-3 top-2 text-emerald-500">
                    <Message />
                  </el-icon>
                </div>
              </div>
              <div class="col-span-2">
                <label class="block text-sm font-medium text-gray-700 mb-2">悬赏内容</label>
                <textarea v-model="form.content" rows="4"
                  class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-emerald-500 focus:border-transparent resize-none"
                  placeholder="请详细描述您的任务需求..."></textarea>
              </div>
            </div>
            <!-- 提交按钮 -->
            <div class="flex justify-end items-center space-x-4">
              <button @click="$emit('close')"
                class="px-6 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors">
                取消
              </button>
              <button @click="submitForm"
                class="!rounded-button px-6 py-2 bg-emerald-500 text-white hover:bg-emerald-600 transition-colors whitespace-nowrap">
                {{ editMode ? '保存修改' : '发布悬赏' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { Close, Upload, Money, Location, Message } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

export default {
  name: 'PostMission',
  components: {
    Close,
    Upload,
    Money,
    Location,
    Message
  },
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    editMode: {
      type: Boolean,
      default: false
    },
    itemData: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      imagePreview: null,  // 用于显示预览图片
      serverImageUrl: null,  // 用于保存服务器返回的URL
      decorationImage1: 'https://ai-public.mastergo.com/ai/img_res/c49870e50a4d8b8a2781fd353f750e4d.jpg',
      decorationImage2: 'https://ai-public.mastergo.com/ai/img_res/c28ae8e93896786bc0baf76029e25eac.jpg',
      form: {
        title: '',
        amount: '',
        deadline: '',
        location: '',
        content: '',
        contact: '',
        contactType: 'QQ'
      }
    }
  },
  watch: {
    itemData: {
      handler(newVal) {
        if (newVal) {
          this.form = { ...newVal }
          this.imagePreview = newVal.image
        }
      },
      immediate: true
    }
  },
  methods: {
    getContactPlaceholder() {
      const placeholders = {
        QQ: '请输入QQ号码',
        WECHAT: '请输入微信号',
        EMAIL: '请输入邮箱地址',
        PHONE: '请输入手机号码'
      }
      return placeholders[this.form.contactType] || '请输入联系方式'
    },

    async handleImageUpload(event) {
      const file = event.target.files[0];
      if (file) {
        try {
          // 创建本地预览
          const reader = new FileReader();
          reader.onload = (e) => {
            this.imagePreview = e.target.result;
          };
          reader.readAsDataURL(file);

          // 上传图片到服务器
          const formData = new FormData();
          formData.append('file', file);
          
          const response = await request({
            url: '/auth/upload-img',
            method: 'post',
            data: formData,
            headers: {
              'Content-Type': 'multipart/form-data'
            }
          });
          
          if (response.data) {
            this.serverImageUrl = response.data; // 保存服务器返回的URL
          }
        } catch (error) {
          ElMessage.error('图片上传失败');
          console.error('图片上传失败:', error);
          // 清除预览
          this.imagePreview = null;
          this.serverImageUrl = null;
        }
      }
    },

    async submitForm() {
      try {
        // 表单验证
        if (!this.form.title || !this.form.amount || !this.form.deadline || 
            !this.form.location || !this.form.content || !this.form.contact) {
          ElMessage.warning('请填写完整信息');
          return;
        }

        // 构造请求数据
        const formData = {
          title: this.form.title,
          description: this.form.content,
          price: parseFloat(this.form.amount),
          location: this.form.location,
          deadline: this.form.deadline,
          images: [],
          publisherContact: this.form.contact,
          publisherContactType: this.form.contactType
        };

        // 如果有上传的图片，添加图片URL
        if (this.serverImageUrl) {
          const imageUrl = typeof this.serverImageUrl === 'object' ? 
            this.serverImageUrl.url : this.serverImageUrl;
          formData.images.push(imageUrl);
        }

        let response;
        if (this.editMode && this.itemData?.id) {
          // 编辑模式
          response = await request({
            url: `/missions/${this.itemData.id}`,
            method: 'put',
            data: formData
          });
          
          if (response) {
            ElMessage.success('修改成功');
            // 触发更新事件
            this.$eventBus.emit('mission-updated');
            // 同时触发刷新事件
            this.$eventBus.emit('refreshMissions');
          }
        } else {
          // 新建模式
          response = await request({
            url: '/missions',
            method: 'post',
            data: formData
          });
          
          if (response) {
            ElMessage.success('发布成功');
            // 触发发布事件
            this.$eventBus.emit('mission-posted');
            // 同时触发刷新事件
            this.$eventBus.emit('refreshMissions');
          }
        }

        // 如果成功，关闭弹窗并重置表单
        if (response) {
          this.$emit('submit', response.data);
          this.$emit('close');
          this.resetForm();
        }
      } catch (error) {
        console.error('操作失败:', error);
        ElMessage.error(error.message || (this.editMode ? '修改失败' : '发布失败'));
      }
    },

    resetForm() {
      this.form = {
        title: '',
        amount: '',
        deadline: '',
        location: '',
        content: '',
        contact: '',
        contactType: 'QQ'
      };
      this.imagePreview = null;
      this.serverImageUrl = null;
    }
  }
}
</script>

<style scoped>
input[type="number"]::-webkit-inner-spin-button,
input[type="number"]::-webkit-outer-spin-button {
  -webkit-appearance: none;
  margin: 0; 
}

input[type="number"] {
  -moz-appearance: textfield;
}

.form-background {
  background-image: linear-gradient(120deg, #f0fff4 0%, #ffffff 100%);
}
</style>