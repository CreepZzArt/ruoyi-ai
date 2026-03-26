import { ref, watch, type Ref } from 'vue'
import type { AssistantMessage } from '../types'

export function useUnreadCount(messages: Ref<AssistantMessage[]>, isOpen: Ref<boolean>) {
    const unreadCount = ref(0)

    watch(
        () => messages.value.length,
        (newLen, oldLen) => {
            if (!isOpen.value && newLen > (oldLen || 0)) {
                unreadCount.value += newLen - (oldLen || 0)
            }
        }
    )

    function resetUnread() {
        unreadCount.value = 0
    }

    return {
        unreadCount,
        resetUnread
    }
}