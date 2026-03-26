import { computed, ref, type Ref } from 'vue'
import type { DialogPosition, DragPosition } from '../types'

interface UseAssistantDragOptions {
    draggable: Ref<boolean>
    initialPosition: DragPosition
    dragButtonRef: Ref<HTMLElement | null>
    dialogRef: Ref<HTMLElement | null>
}

export function useAssistantDrag(options: UseAssistantDragOptions) {
    const buttonPosition = ref<DragPosition>({ ...options.initialPosition })
    const dialogPosition = ref<DialogPosition>({ x: null, y: null })
    const isDragging = ref(false)
    const isDraggingDialog = ref(false)

    let buttonDragOffset = { x: 0, y: 0 }
    let dialogDragOffset = { x: 0, y: 0 }
    let dragStartPoint = { x: 0, y: 0 }
    let dialogDragStartPoint = { x: 0, y: 0 }
    let hasButtonMoved = false
    let hasDialogMoved = false
    let isButtonPointerDown = false
    let isDialogPointerDown = false
    const DRAG_THRESHOLD = 6

    const buttonStyle = computed(() => ({
        position: 'fixed',
        left: `${buttonPosition.value.x}px`,
        top: `${buttonPosition.value.y}px`,
        cursor: options.draggable.value ? (isDragging.value ? 'grabbing' : 'grab') : 'pointer'
    }))

    const dialogStyle = computed(() => {
        if (dialogPosition.value.x === null || dialogPosition.value.y === null) return {}
        return {
            position: 'fixed',
            left: `${dialogPosition.value.x}px`,
            top: `${dialogPosition.value.y}px`,
            margin: 0
        }
    })

    function startDrag(event: MouseEvent | TouchEvent, isOpen: boolean) {
        if (!options.draggable.value || isOpen) return
        isButtonPointerDown = true
        const point = 'touches' in event ? event.touches[0] : event
        dragStartPoint = { x: point.clientX, y: point.clientY }
        buttonDragOffset = {
            x: point.clientX - buttonPosition.value.x,
            y: point.clientY - buttonPosition.value.y
        }
        hasButtonMoved = false
        isDragging.value = false
    }

    function onDrag(event: MouseEvent | TouchEvent) {
        if (!isButtonPointerDown) return
        const point = 'touches' in event ? event.touches[0] : event
        const deltaX = point.clientX - dragStartPoint.x
        const deltaY = point.clientY - dragStartPoint.y

        if (!hasButtonMoved && Math.hypot(deltaX, deltaY) < DRAG_THRESHOLD) return
        hasButtonMoved = true
        isDragging.value = true

        const buttonWidth = options.dragButtonRef.value?.offsetWidth || 60
        const buttonHeight = options.dragButtonRef.value?.offsetHeight || 60

        buttonPosition.value = {
            x: Math.min(Math.max(0, point.clientX - buttonDragOffset.x), window.innerWidth - buttonWidth),
            y: Math.min(Math.max(0, point.clientY - buttonDragOffset.y), window.innerHeight - buttonHeight)
        }
    }

    function stopDrag() {
        isButtonPointerDown = false
        requestAnimationFrame(() => {
            isDragging.value = false
            hasButtonMoved = false
        })
    }

    function startDragDialog(event: MouseEvent | TouchEvent) {
        if (!options.dialogRef.value) return
        isDialogPointerDown = true
        const point = 'touches' in event ? event.touches[0] : event
        const rect = options.dialogRef.value.getBoundingClientRect()

        dialogDragStartPoint = { x: point.clientX, y: point.clientY }
        dialogPosition.value = { x: rect.left, y: rect.top }
        dialogDragOffset = { x: point.clientX - rect.left, y: point.clientY - rect.top }
        hasDialogMoved = false
        isDraggingDialog.value = false
    }

    function onDragDialog(event: MouseEvent | TouchEvent) {
        if (!isDialogPointerDown || !options.dialogRef.value) return

        const point = 'touches' in event ? event.touches[0] : event
        const deltaX = point.clientX - dialogDragStartPoint.x
        const deltaY = point.clientY - dialogDragStartPoint.y

        if (!hasDialogMoved && Math.hypot(deltaX, deltaY) < DRAG_THRESHOLD) return
        hasDialogMoved = true
        isDraggingDialog.value = true

        const dialogWidth = options.dialogRef.value.offsetWidth
        const dialogHeight = options.dialogRef.value.offsetHeight

        dialogPosition.value = {
            x: Math.min(Math.max(12, point.clientX - dialogDragOffset.x), window.innerWidth - dialogWidth - 12),
            y: Math.min(Math.max(12, point.clientY - dialogDragOffset.y), window.innerHeight - dialogHeight - 12)
        }
    }

    function stopDragDialog() {
        isDialogPointerDown = false
        isDraggingDialog.value = false
        hasDialogMoved = false
    }

    function handleResize() {
        const buttonWidth = options.dragButtonRef.value?.offsetWidth || 60
        const buttonHeight = options.dragButtonRef.value?.offsetHeight || 60

        buttonPosition.value = {
            x: Math.min(buttonPosition.value.x, window.innerWidth - buttonWidth),
            y: Math.min(buttonPosition.value.y, window.innerHeight - buttonHeight)
        }

        if (
            options.dialogRef.value &&
            dialogPosition.value.x !== null &&
            dialogPosition.value.y !== null
        ) {
            dialogPosition.value = {
                x: Math.min(dialogPosition.value.x, window.innerWidth - options.dialogRef.value.offsetWidth - 12),
                y: Math.min(dialogPosition.value.y, window.innerHeight - options.dialogRef.value.offsetHeight - 12)
            }
        }
    }

    return {
        buttonPosition,
        dialogPosition,
        isDragging,
        isDraggingDialog,
        buttonStyle,
        dialogStyle,
        hasButtonMoved: () => hasButtonMoved,
        startDrag,
        onDrag,
        stopDrag,
        startDragDialog,
        onDragDialog,
        stopDragDialog,
        handleResize
    }
}