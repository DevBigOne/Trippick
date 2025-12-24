<script setup lang="ts">
import { useHotPlans } from "@/composables/useHotPlans";
import { useRouter } from "vue-router";
import {
  Eye,
  Heart,
  Map,
  ArrowRight,
  GitFork,
  ChevronLeft,
  ChevronRight,
} from "lucide-vue-next";
import { ref } from "vue";

const router = useRouter();
const { hotPlans, isLoading } = useHotPlans(10); // 스크롤을 위해 충분한 계획 가져오기

// 이벤트 정의
const emit = defineEmits<{
  (e: "plan-click", plan: any): void;
}>();

const props = defineProps<{
  selectedPlanId?: number | null;
}>();

const handlePlanClick = (plan: any) => {
  emit("plan-click", plan);
};

const goToPlanDetail = (planId: number) => {
  router.push(`/plans/${planId}`);
};

const goToCommunity = () => {
  router.push("/community");
};

const handleThumbnailError = (e: Event) => {
  const target = e.target as HTMLImageElement;
  target.src =
    "https://images.unsplash.com/photo-1516738901171-8eb4fc13bd20?auto=format&fit=crop&q=80";
};

const handleProfileError = (e: Event, author: string) => {
  const target = e.target as HTMLImageElement;
  target.src = "https://api.dicebear.com/7.x/avataaars/svg?seed=" + author;
};

// 스크롤 로직
const scrollContainer = ref<HTMLElement | null>(null);

const scroll = (direction: "left" | "right") => {
  if (scrollContainer.value) {
    const firstCard = scrollContainer.value.firstElementChild as HTMLElement;
    if (!firstCard) return;

    const cardWidth = firstCard.offsetWidth;
    const gap = 24; // gap-6
    const slotWidth = cardWidth + gap;
    
    // 현재 스크롤 위치에서 몇 번째 슬롯인지 계산
    const currentScroll = scrollContainer.value.scrollLeft;
    const currentSlot = Math.round(currentScroll / slotWidth);
    
    // 방향에 따라 목표 슬롯 결정
    const targetSlot = direction === "left" ? currentSlot - 1 : currentSlot + 1;
    
    scrollContainer.value.scrollTo({
      left: targetSlot * slotWidth,
      behavior: "smooth",
    });
  }
};
</script>

<template>
  <div class="py-16 bg-gray-50/50">
    <div class="container mx-auto px-4">
      <!-- 섹션 헤더 -->
      <div class="flex flex-col md:flex-row md:items-end justify-between mb-12 gap-4">
        <div>
          <span class="inline-block py-1 px-3 rounded-full bg-blue-50 text-blue-600 text-[10px] font-bold tracking-[0.2em] uppercase mb-3">
            Trending
          </span>
          <h2 class="text-3xl md:text-4xl font-black text-slate-900 mb-3 tracking-tighter">
            지금 뜨는 여행 일정
          </h2>
          <p class="text-slate-500 font-medium break-keep">
            다른 여행자들의 검증된 인기 코스를 확인해보세요
          </p>
        </div>

        <button
          @click="goToCommunity"
          class="text-blue-600 font-medium hover:text-blue-700 flex items-center gap-1 transition-colors"
        >
          전체보기
          <ArrowRight class="w-4 h-4" />
        </button>
      </div>

      <!-- 로딩 상태 -->
      <div v-if="isLoading" class="flex gap-6 overflow-hidden">
        <div
          v-for="i in 3"
          :key="i"
          class="min-w-[300px] md:min-w-[400px] h-80 bg-gray-200 animate-pulse rounded-2xl"
        ></div>
      </div>

      <!-- 캐러셀 컨테이너 -->
      <div v-else class="relative group px-2">
        <!-- 네비게이션 버튼 -->
        <button
          @click.stop="scroll('left')"
          class="absolute left-0 top-1/2 -translate-y-1/2 -translate-x-2 xl:-translate-x-8 z-20 w-14 h-14 bg-white/90 backdrop-blur-sm rounded-full shadow-xl border border-gray-100 flex items-center justify-center text-gray-700 hover:text-blue-600 hover:scale-110 transition-all focus:outline-none opacity-0 group-hover:opacity-100 duration-300"
          aria-label="Previous"
        >
          <ChevronLeft class="w-8 h-8" />
        </button>

        <button
          @click.stop="scroll('right')"
          class="absolute right-0 top-1/2 -translate-y-1/2 translate-x-2 xl:translate-x-8 z-20 w-14 h-14 bg-white/90 backdrop-blur-sm rounded-full shadow-xl border border-gray-100 flex items-center justify-center text-gray-700 hover:text-blue-600 hover:scale-110 transition-all focus:outline-none opacity-0 group-hover:opacity-100 duration-300"
          aria-label="Next"
        >
          <ChevronRight class="w-8 h-8" />
        </button>

        <div
          ref="scrollContainer"
          class="flex gap-6 overflow-x-auto py-12 px-6 snap-x snap-mandatory scroll-px-6 scrollbar-hide relative z-0"
          style="scrollbar-width: none; -ms-overflow-style: none"
        >
          <div
            v-for="plan in hotPlans"
            :key="plan.id"
            @click.stop="handlePlanClick(plan)"
            class="snap-start shrink-0 w-full md:w-[calc(50%-0.75rem)] xl:w-[calc(33.333%-1rem)] bg-white rounded-2xl shadow-sm hover:shadow-xl transition-all duration-300 cursor-pointer overflow-hidden transform-gpu flex flex-col"
            :class="{
              'ring-2 ring-blue-500 ring-offset-2 shadow-xl -translate-y-2':
                selectedPlanId === plan.id,
              'hover:-translate-y-2': selectedPlanId !== plan.id,
            }"
          >
            <!-- 썸네일 이미지 -->
            <div class="relative h-64 overflow-hidden shrink-0">
              <img
                :src="plan.thumbnailUrl || '/images/default-thumbnail.jpg'"
                alt="Plan Thumbnail"
                class="w-full h-full object-cover transition-transform duration-500 hover:scale-105"
                @error="handleThumbnailError"
              />
            </div>

            <!-- 콘텐츠 -->
            <div class="p-6 flex flex-col flex-1">
              <h3 class="text-xl font-bold text-gray-900 mb-3 line-clamp-1">
                {{ plan.title }}
              </h3>

              <!-- 사용자 정보 & 날짜 -->
              <div class="flex items-center gap-2 mb-4">
                <div class="w-8 h-8 rounded-full bg-gray-200 overflow-hidden">
                  <img
                    :src="
                      plan.authorProfileImage || '/images/default-profile.png'
                    "
                    class="w-full h-full object-cover"
                    @error="(e) => handleProfileError(e, plan.author)"
                  />
                </div>
                <div class="flex flex-col">
                  <span class="text-sm font-medium text-gray-700">{{
                    plan.author
                  }}</span>
                  <span class="text-xs text-gray-400">{{
                    plan.createdAt ? new Date(plan.createdAt).toLocaleDateString() : '-'
                  }}</span>
                </div>
              </div>

              <!-- Stats Footer -->
              <div
                class="mt-auto pt-4 border-t border-gray-50 flex items-center justify-between"
              >
                <div class="flex items-center gap-3 text-gray-500 text-sm">
                  <div class="flex items-center gap-1">
                    <Heart class="w-4 h-4 text-rose-400" />
                    <span>{{ plan.likeCount }}</span>
                  </div>
                  <div class="flex items-center gap-1">
                    <GitFork class="w-4 h-4 text-purple-500" />
                    <span>{{ plan.forkCount || 0 }}</span>
                  </div>
                  <div class="flex items-center gap-1">
                    <Eye class="w-4 h-4" />
                    <span>{{ plan.viewCount }}</span>
                  </div>
                </div>

                <!-- Detail View Button -->
                <button
                  @click.stop="goToPlanDetail(plan.id)"
                  class="text-sm font-bold text-blue-600 hover:bg-blue-50 px-4 py-2 rounded-lg transition-colors border border-blue-100"
                >
                  상세 조회
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Blur effect on right edge to indicate scrolling (optional, maybe overlap with buttons?) -->
        <!-- Just removing the blur to keep it clean with buttons -->
      </div>
    </div>
  </div>
</template>

<style scoped>
.scrollbar-hide::-webkit-scrollbar {
  display: none;
}
</style>
