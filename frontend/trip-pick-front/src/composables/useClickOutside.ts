import { onMounted, onUnmounted, type Ref } from 'vue';

export function useClickOutside(
  target: Ref<HTMLElement | null>,
  callback: () => void
) {
  const listener = (event: MouseEvent) => {
    if (!target.value || target.value.contains(event.target as Node)) {
      return;
    }
    callback();
  };

  onMounted(() => {
    document.addEventListener('mousedown', listener);
  });

  onUnmounted(() => {
    document.removeEventListener('mousedown', listener);
  });
}
