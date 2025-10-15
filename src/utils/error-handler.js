import { ElMessage } from 'element-plus'

// 错误消息映射
const errorMessages = {
    // 网络错误
    'Network Error': '网络连接失败，请检查您的网络',
    'timeout': '请求超时，请稍后重试',
    
    // HTTP状态码错误
    400: '请求参数错误',
    401: '未登录或登录已过期',
    403: '没有权限访问该资源',
    404: '请求的资源不存在',
    500: '服务器内部错误',
    502: '网关错误',
    503: '服务暂时不可用',
    504: '网关超时',
}

// 统一错误处理函数
export const handleApiError = (error) => {
    console.error('API Error:', error)
    
    let message = '操作失败'
    
    if (error.response) {
        // 服务器返回了错误响应
        const status = error.response.status
        const serverMessage = error.response.data?.message
        
        // 优先使用服务器返回的错误消息
        message = serverMessage || errorMessages[status] || `请求失败 (${status})`
        
        // 特殊状态码处理
        if (status === 401) {
            // 可以在这里处理登录过期的情况
            // 例如：重定向到登录页面
            // router.push('/login')
        }
    } else if (error.request) {
        // 请求已发出但没有收到响应
        if (error.message.includes('timeout')) {
            message = errorMessages['timeout']
        } else {
            message = errorMessages['Network Error']
        }
    } else {
        // 请求配置出错
        message = error.message
    }
    
    // 显示错误消息
    ElMessage.error({
        message,
        duration: 5000,
        showClose: true
    })
    
    return Promise.reject(error)
}
