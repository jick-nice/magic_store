import { ref } from 'vue'

export const eventBus = {
    emitter: null,
    install(app) {
        const emitter = ref({})
        app.config.globalProperties.$eventBus = {
            emit(event, ...args) {
                emitter.value[event]?.forEach(callback => callback(...args))
            },
            on(event, callback) {
                if (!emitter.value[event]) {
                    emitter.value[event] = []
                }
                emitter.value[event].push(callback)
            },
            off(event, callback) {
                if (!emitter.value[event]) return
                if (!callback) {
                    emitter.value[event] = []
                    return
                }
                emitter.value[event] = emitter.value[event].filter(cb => cb !== callback)
            }
        }
        this.emitter = app.config.globalProperties.$eventBus
    }
}
