<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from "vue";
import { Search, X, Plus, Tag as TagIcon } from "lucide-vue-next";
import { ALL_TAG_CATEGORIES, searchTags } from "../utils/tags";

const props = withDefaults(
  defineProps<{
    selectedTags: string[];
    mode?: "all" | "display" | "input"; // 'all' | 'display' | 'input'
  }>(),
  {
    mode: "all",
  }
);

const emit = defineEmits<{
  (e: "update:selectedTags", tags: string[]): void;
}>();

const searchQuery = ref("");
const showDropdown = ref(false);
const customTag = ref("");
const dropdownRef = ref<HTMLDivElement | null>(null);

// 검색 결과
const searchResults = computed(() =>
  searchQuery.value ? searchTags(searchQuery.value) : []
);

// 추천 태그 (자주 사용되는 태그) - 국내 전용
const recommendedTags = [
  "가족여행",
  "혼자여행",
  "커플여행",
  "친구여행",
  "힐링",
  "맛집투어",
  "카페투어",
  "자연경관",
  "서울",
  "부산",
  "제주",
  "강릉",
  "경주",
  "전주",
  "1박2일",
  "2박3일",
  "당일치기",
];

// 태그 추가
const addTag = (tag: string) => {
  if (!props.selectedTags.includes(tag)) {
    emit("update:selectedTags", [...props.selectedTags, tag]);
  }
  searchQuery.value = "";
  showDropdown.value = false;
};

// 태그 제거
const removeTag = (tag: string) => {
  emit(
    "update:selectedTags",
    props.selectedTags.filter((t) => t !== tag)
  );
};

// 커스텀 태그 추가
const addCustomTag = () => {
  const trimmedTag = customTag.value.trim();
  if (trimmedTag && !props.selectedTags.includes(trimmedTag)) {
    emit("update:selectedTags", [...props.selectedTags, trimmedTag]);
    customTag.value = "";
  }
};

// 드롭다운 외부 클릭 감지
const handleClickOutside = (event: MouseEvent) => {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target as Node)) {
    showDropdown.value = false;
  }
};

onMounted(() => {
  document.addEventListener("mousedown", handleClickOutside);
});

onUnmounted(() => {
  document.removeEventListener("mousedown", handleClickOutside);
});
</script>

<template>
  <div class="space-y-4">
    <!-- 선택된 태그 (Display Mode or All) -->
    <div v-if="mode !== 'input' && selectedTags.length > 0" class="flex flex-wrap gap-2">
      <div
        v-for="tag in selectedTags"
        :key="tag"
        class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 border-transparent bg-secondary text-secondary-foreground hover:bg-secondary/80 cursor-pointer hover:bg-red-100 bg-gray-100 text-gray-800"
        @click="removeTag(tag)"
      >
        {{ tag }}
        <X class="w-3 h-3 ml-1" />
      </div>
    </div>

    <!-- 입력 영역 (Input Mode or All) -->
    <div v-if="mode !== 'display'" class="space-y-4">
      <!-- 검색 입력 -->
      <div class="relative" ref="dropdownRef">
        <div class="relative">
          <Search
            class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400"
          />
          <input
            type="text"
            placeholder="태그 검색..."
            v-model="searchQuery"
            @focus="showDropdown = true"
            class="w-full pl-10 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500 text-sm"
          />
        </div>

        <!-- 드롭다운 -->
        <div
          v-if="showDropdown"
          class="absolute z-50 w-full mt-2 max-h-96 overflow-y-auto shadow-lg border-0 bg-white rounded-lg min-w-[300px] right-0"
        >
          <div class="p-4">
            <div v-if="searchQuery">
              <!-- 검색 결과 -->
              <div v-if="searchResults.length > 0">
                <p class="text-sm text-gray-600 mb-3">
                  검색 결과 ({{ searchResults.length }})
                </p>
                <div class="flex flex-wrap gap-2">
                  <div
                    v-for="tag in searchResults"
                    :key="tag"
                    class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 border-gray-200 text-gray-800 cursor-pointer hover:bg-purple-100 hover:border-purple-500"
                    @click="addTag(tag)"
                  >
                    <Plus class="w-3 h-3 mr-1" />
                    {{ tag }}
                  </div>
                </div>
              </div>
              <p v-else class="text-sm text-gray-500 text-center py-4">
                검색 결과가 없습니다
              </p>
            </div>

            <div v-else class="space-y-4">
              <!-- 추천 태그 -->
              <div>
                <div class="flex items-center gap-2 mb-3">
                  <TagIcon class="w-4 h-4 text-purple-600" />
                  <p class="text-sm font-semibold text-gray-700">추천 태그</p>
                </div>
                <div class="flex flex-wrap gap-2">
                  <div
                    v-for="tag in recommendedTags
                      .filter((t) => !selectedTags.includes(t))
                      .slice(0, 8)"
                    :key="tag"
                    class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 border-gray-200 text-gray-800 cursor-pointer hover:bg-purple-100 hover:border-purple-500"
                    @click="addTag(tag)"
                  >
                    <Plus class="w-3 h-3 mr-1" />
                    {{ tag }}
                  </div>
                </div>
              </div>

              <!-- 카테고리별 태그 -->
              <div
                v-for="category in ALL_TAG_CATEGORIES"
                :key="category.category"
              >
                <div class="flex items-center gap-2 mb-3">
                  <span class="text-lg">{{ category.icon }}</span>
                  <p class="text-sm font-semibold text-gray-700">
                    {{ category.category }}
                  </p>
                </div>
                <div class="flex flex-wrap gap-2 max-h-32 overflow-y-auto">
                  <div
                    v-for="tag in category.tags
                      .filter((t) => !selectedTags.includes(t))
                      .slice(0, 20)"
                    :key="tag"
                    class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 border-gray-200 text-gray-800 cursor-pointer hover:bg-purple-100 hover:border-purple-500"
                    @click="addTag(tag)"
                  >
                    <Plus class="w-3 h-3 mr-1" />
                    {{ tag }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 커스텀 태그 입력 -->
      <div class="flex gap-2">
        <input
          type="text"
          placeholder="직접 태그 입력 (예: 힐링여행, 워케이션)"
          v-model="customTag"
          @keypress.enter="addCustomTag"
          class="flex-1 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
        />
        <button
          @click="addCustomTag"
          class="inline-flex items-center justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 border border-input bg-background hover:bg-accent hover:text-accent-foreground h-10 px-4 py-2"
        >
          <Plus class="w-4 h-4 mr-1" />
          추가
        </button>
      </div>

      <p class="text-xs text-gray-500">
        💡 태그를 추가하면 다른 사용자들이 여행 계획을 더 쉽게 찾을 수 있어요
      </p>
    </div>
  </div>
</template>
