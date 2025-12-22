import { ref, onMounted } from 'vue';
import { getHotPlans } from '../api/planner';

export function useHotPlans(limit?: number) {
    const hotPlans = ref<any[]>([]);
    const isLoading = ref(false);
    const error = ref<any>(null);

    const fetchHotPlans = async () => {
        isLoading.value = true;
        error.value = null;
        try {
            const response = await getHotPlans();
            // 백엔드는 보통 상위 5개를 반환하지만, 데이터가 더 많을 경우 프론트엔드 제한을 따름
            let data = response.data;
            if (limit && data.length > limit) {
                data = data.slice(0, limit);
            }
            hotPlans.value = data;
        } catch (err) {
            console.error("Failed to fetch hot plans:", err);
            error.value = err;
        } finally {
            isLoading.value = false;
        }
    };

    onMounted(() => {
        fetchHotPlans();
    });

    return {
        hotPlans,
        isLoading,
        error,
        refetch: fetchHotPlans
    };
}
