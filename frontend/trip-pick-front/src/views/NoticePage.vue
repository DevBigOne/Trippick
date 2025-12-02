<script setup lang="ts">
import { ref, computed } from "vue";
import {
  Bell,
  Pin,
  Calendar,
  ChevronRight,
  Search,
  TrendingUp,
  AlertCircle,
  Sparkles,
  Megaphone,
  Plus,
} from "lucide-vue-next";
import Modal from "../components/Modal.vue";

interface Notice {
  id: number;
  title: string;
  content: string;
  date: string;
  category: "업데이트" | "점검" | "이벤트" | "안내" | "긴급";
  isPinned?: boolean;
  isNew?: boolean;
  views?: number;
}

const searchQuery = ref("");
const selectedNotice = ref<Notice | null>(null);
const selectedCategory = ref<string>("전체");
const isWriteDialogOpen = ref(false);

const noticeList = ref<Notice[]>([
  {
    id: 1,
    title: "🎉 TripPick 정식 오픈을 축하합니다!",
    content: `안녕하세요, TripPick 팀입니다.

드디어 여러분과 함께할 수 있게 되어 매우 기쁩니다! 🎊

TripPick은 여행을 사랑하는 모든 분들을 위한 플랫폼입니다. 여행 계획을 쉽게 세우고, 다른 사람들의 멋진 여행 계획을 참고하며, 함께 여행을 준비할 수 있는 공간을 만들고자 했습니다.

주요 기능:
• 직관적인 여행 플래너
• 위치 기반 핫플레이스 추천
• 커뮤니티 공유 및 Fork 기능
• 협업 여행 계획
• AI 챗봇 도우미

앞으로도 여러분의 소중한 의견을 바탕으로 더 나은 서비스를 제공하겠습니다.

감사합니다! ✈️`,
    date: "2025-11-17",
    category: "안내",
    isPinned: true,
    isNew: true,
    views: 1247,
  },
  {
    id: 2,
    title: "[긴급] 서버 점검 안내 (11/20 02:00~04:00)",
    content: `안정적인 서비스 제공을 위한 서버 점검이 예정되어 있습니다.

점검 일시: 2025년 11월 20일 (수) 02:00 ~ 04:00 (약 2시간)

점검 내용:
• 서버 안정화 작업
• 데이터베이스 최적화
• 보안 업데이트

점검 시간 동안 서비스 이용이 일시적으로 중단될 수 있습니다.
이용에 불편을 드려 죄송합니다.`,
    date: "2025-11-16",
    category: "점검",
    isPinned: true,
    isNew: true,
    views: 892,
  },
  {
    id: 3,
    title: "🎁 11월 이벤트: 여행 계획 공유하고 상품 받자!",
    content: `11월 한 달간 진행되는 특별 이벤트를 소개합니다!

이벤트 기간: 2025.11.01 ~ 2025.11.30

참여 방법:
1. 나만의 여행 계획 만들기
2. 커뮤니티에 공유하기
3. #11월이벤트 태그 추가하기

경품:
• 1등 (1명): 제주도 왕복 항공권
• 2등 (3명): 스타벅스 기프티콘 5만원권
• 3등 (10명): 편의점 상품권 1만원권

많은 참여 부탁드립니다! 🎉`,
    date: "2025-11-15",
    category: "이벤트",
    isPinned: false,
    isNew: true,
    views: 2341,
  },
  {
    id: 4,
    title: "새로운 기능 업데이트: 이미지 업로드 기능 추가",
    content: `여행 계획에 더욱 생동감을 불어넣을 수 있는 기능이 추가되었습니다!

업데이트 내용:
• 여행 계획 대표 이미지 업로드 가능
• 드래그 & 드롭 업로드 지원
• 이미지 미리보기 기능
• 최대 5MB까지 업로드 가능

커뮤니티에 공유할 때 여러분의 여행 계획이 더욱 돋보일 거예요!

지금 바로 플래너에서 확인해보세요! 📸`,
    date: "2025-11-14",
    category: "업데이트",
    isPinned: false,
    isNew: false,
    views: 1523,
  },
  {
    id: 5,
    title: "Google Maps API 설정 가이드",
    content: `TripPick의 지도 기능을 사용하기 위한 설정 방법을 안내합니다.

개발자 가이드:

1. Google Cloud Console에서 API 키 발급
2. Maps JavaScript API 활성화
3. Places API 활성화
4. 코드에 API 키 설정

자세한 내용은 사용 가이드를 참고해주세요.

문의사항이 있으시면 언제든지 고객지원으로 연락주세요!`,
    date: "2025-11-13",
    category: "안내",
    isPinned: false,
    isNew: false,
    views: 756,
  },
  {
    id: 6,
    title: "커뮤니티 가이드라인 안내",
    content: `모두가 즐거운 커뮤니티를 만들기 위한 가이드라인입니다.

금지 사항:
• 욕설 및 비방
• 상업적 광고
• 개인정보 무단 게시
• 저작권 침해 콘텐츠

위반 시 게시물 삭제 및 계정 정지 조치가 있을 수 있습니다.

함께 만드는 건강한 커뮤니티, TripPick이 함께합니다! 🤝`,
    date: "2025-11-10",
    category: "안내",
    isPinned: false,
    isNew: false,
    views: 634,
  },
  {
    id: 7,
    title: "v1.0.0 정식 버전 릴리즈",
    content: `TripPick v1.0.0 정식 버전이 출시되었습니다!

주요 기능:
✅ 여행 플래너
✅ 커뮤니티 게시판
✅ 핫플레이스 지도
✅ Fork 기능
✅ 협업 초대 기능
✅ AI 챗봇

앞으로도 지속적인 업데이트를 통해 더 나은 서비스를 제공하겠습니다.

여러분의 피드백을 기다립니다! 💜`,
    date: "2025-11-05",
    category: "업데이트",
    isPinned: false,
    isNew: false,
    views: 1891,
  },
]);

// Form state
const formTitle = ref("");
const formContent = ref("");
const formCategory = ref<"업데이트" | "점검" | "이벤트" | "안내" | "긴급">(
  "안내"
);
const formIsPinned = ref(false);

const categories = ["전체", "업데이트", "점검", "이벤트", "안내", "긴급"];

const handleSubmit = () => {
  if (!formTitle.value.trim() || !formContent.value.trim()) {
    alert("제목과 내용을 입력해주세요.");
    return;
  }

  const newNotice: Notice = {
    id: Math.max(...noticeList.value.map((n) => n.id), 0) + 1,
    title: formTitle.value,
    content: formContent.value,
    category: formCategory.value,
    date: new Date().toISOString().split("T")[0] || "",
    isPinned: formIsPinned.value,
    isNew: true,
    views: 0,
  };

  noticeList.value = [newNotice, ...noticeList.value];
  selectedNotice.value = newNotice;
  isWriteDialogOpen.value = false;

  // Reset form
  formTitle.value = "";
  formContent.value = "";
  formCategory.value = "안내";
  formIsPinned.value = false;
};

const getCategoryColor = (category: string) => {
  switch (category) {
    case "업데이트":
      return "bg-blue-100 text-blue-700 border-blue-300";
    case "점검":
      return "bg-red-100 text-red-700 border-red-300";
    case "이벤트":
      return "bg-purple-100 text-purple-700 border-purple-300";
    case "안내":
      return "bg-green-100 text-green-700 border-green-300";
    case "긴급":
      return "bg-orange-100 text-orange-700 border-orange-300";
    default:
      return "bg-gray-100 text-gray-700 border-gray-300";
  }
};

const getCategoryIcon = (category: string) => {
  switch (category) {
    case "업데이트":
      return Sparkles;
    case "점검":
      return AlertCircle;
    case "이벤트":
      return Megaphone;
    case "안내":
      return Bell;
    case "긴급":
      return AlertCircle;
    default:
      return Bell;
  }
};

const filteredNotices = computed(() => {
  return noticeList.value.filter((notice) => {
    const matchesCategory =
      selectedCategory.value === "전체" ||
      notice.category === selectedCategory.value;
    const matchesSearch =
      notice.title.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      notice.content.toLowerCase().includes(searchQuery.value.toLowerCase());
    return matchesCategory && matchesSearch;
  });
});

const pinnedNotices = computed(() =>
  filteredNotices.value.filter((n) => n.isPinned)
);
const regularNotices = computed(() =>
  filteredNotices.value.filter((n) => !n.isPinned)
);
</script>

<template>
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <!-- Header -->
    <div class="mb-8">
      <div class="flex items-center justify-between gap-3 mb-4">
        <div class="flex items-center gap-3">
          <div
            class="w-12 h-12 bg-gradient-to-br from-blue-500 to-purple-600 rounded-xl flex items-center justify-center"
          >
            <Bell class="w-6 h-6 text-white" />
          </div>
          <div>
            <h1
              class="text-3xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent"
            >
              공지사항
            </h1>
            <p class="text-sm text-gray-600">
              TripPick의 새로운 소식을 확인하세요
            </p>
          </div>
        </div>
        <button
          @click="isWriteDialogOpen = true"
          class="bg-gradient-to-r from-blue-500 to-purple-600 text-white px-4 py-2 rounded-md flex items-center gap-2 hover:from-blue-600 hover:to-purple-700 transition-colors"
        >
          <Plus class="w-4 h-4" />
          <span class="hidden sm:inline">글쓰기</span>
        </button>
      </div>

      <!-- Search and Filter -->
      <div class="flex flex-col sm:flex-row gap-4 mb-6">
        <div class="flex-1 relative">
          <Search
            class="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400"
          />
          <input
            placeholder="공지사항 검색..."
            v-model="searchQuery"
            class="w-full pl-10 h-10 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
          />
        </div>
      </div>

      <!-- Category Filters -->
      <div class="flex gap-2 flex-wrap">
        <button
          v-for="category in categories"
          :key="category"
          @click="selectedCategory = category"
          class="px-3 py-1.5 rounded-md text-sm font-medium transition-colors border"
          :class="
            selectedCategory === category
              ? 'bg-gradient-to-r from-blue-500 to-purple-600 text-white border-transparent'
              : 'bg-white text-gray-700 border-gray-300 hover:bg-gray-50'
          "
        >
          {{ category }}
        </button>
      </div>
    </div>

    <!-- Stats -->
    <div class="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-8">
      <div
        class="bg-gradient-to-br from-blue-50 to-blue-100 rounded-lg p-6 shadow-md"
      >
        <div class="flex items-center gap-3">
          <div
            class="w-10 h-10 rounded-lg bg-blue-500 flex items-center justify-center"
          >
            <Bell class="w-5 h-5 text-white" />
          </div>
          <div>
            <p class="text-sm text-gray-600">전체 공지</p>
            <p class="text-2xl font-bold text-blue-900">
              {{ noticeList.length }}개
            </p>
          </div>
        </div>
      </div>

      <div
        class="bg-gradient-to-br from-purple-50 to-purple-100 rounded-lg p-6 shadow-md"
      >
        <div class="flex items-center gap-3">
          <div
            class="w-10 h-10 rounded-lg bg-purple-500 flex items-center justify-center"
          >
            <Sparkles class="w-5 h-5 text-white" />
          </div>
          <div>
            <p class="text-sm text-gray-600">새 소식</p>
            <p class="text-2xl font-bold text-purple-900">
              {{ noticeList.filter((n) => n.isNew).length }}개
            </p>
          </div>
        </div>
      </div>

      <div
        class="bg-gradient-to-br from-orange-50 to-orange-100 rounded-lg p-6 shadow-md"
      >
        <div class="flex items-center gap-3">
          <div
            class="w-10 h-10 rounded-lg bg-orange-500 flex items-center justify-center"
          >
            <Pin class="w-5 h-5 text-white" />
          </div>
          <div>
            <p class="text-sm text-gray-600">고정 공지</p>
            <p class="text-2xl font-bold text-orange-900">
              {{ pinnedNotices.length }}개
            </p>
          </div>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <!-- Notice List -->
      <div class="lg:col-span-1 space-y-3">
        <!-- Pinned Notices -->
        <div v-if="pinnedNotices.length > 0" class="mb-4">
          <div class="flex items-center gap-2 mb-2 px-2">
            <Pin class="w-4 h-4 text-orange-600" />
            <p class="text-sm font-semibold text-gray-700">고정 공지</p>
          </div>
          <div
            v-for="notice in pinnedNotices"
            :key="notice.id"
            @click="selectedNotice = notice"
            class="bg-white rounded-lg shadow-sm cursor-pointer transition-all hover:shadow-lg border-l-4 p-4 mb-3"
            :class="
              selectedNotice?.id === notice.id
                ? 'border-l-purple-500 bg-purple-50'
                : 'border-l-orange-400 hover:border-l-purple-400'
            "
          >
            <div class="flex items-start justify-between gap-2 mb-2">
              <span
                class="border flex items-center gap-1 px-2 py-0.5 rounded text-xs font-medium"
                :class="getCategoryColor(notice.category)"
              >
                <component
                  :is="getCategoryIcon(notice.category)"
                  class="w-3 h-3"
                />
                {{ notice.category }}
              </span>
              <span
                v-if="notice.isNew"
                class="bg-red-500 text-white text-xs px-1.5 py-0.5 rounded font-bold"
              >
                NEW
              </span>
            </div>
            <h3 class="font-semibold text-sm mb-2 line-clamp-2">
              {{ notice.title }}
            </h3>
            <div
              class="flex items-center justify-between text-xs text-gray-500"
            >
              <div class="flex items-center gap-1">
                <Calendar class="w-3 h-3" />
                {{ notice.date }}
              </div>
              <div class="flex items-center gap-1">
                <TrendingUp class="w-3 h-3" />
                {{ notice.views }}
              </div>
            </div>
          </div>
        </div>

        <!-- Regular Notices -->
        <div v-if="regularNotices.length > 0">
          <p class="text-sm font-semibold text-gray-700 mb-2 px-2">일반 공지</p>
          <div
            v-for="notice in regularNotices"
            :key="notice.id"
            @click="selectedNotice = notice"
            class="bg-white rounded-lg shadow-sm cursor-pointer transition-all hover:shadow-lg border-l-4 p-4 mb-3"
            :class="
              selectedNotice?.id === notice.id
                ? 'border-l-purple-500 bg-purple-50'
                : 'border-l-blue-300 hover:border-l-purple-400'
            "
          >
            <div class="flex items-start justify-between gap-2 mb-2">
              <span
                class="border flex items-center gap-1 px-2 py-0.5 rounded text-xs font-medium"
                :class="getCategoryColor(notice.category)"
              >
                <component
                  :is="getCategoryIcon(notice.category)"
                  class="w-3 h-3"
                />
                {{ notice.category }}
              </span>
              <span
                v-if="notice.isNew"
                class="bg-red-500 text-white text-xs px-1.5 py-0.5 rounded font-bold"
              >
                NEW
              </span>
            </div>
            <h3 class="font-semibold text-sm mb-2 line-clamp-2">
              {{ notice.title }}
            </h3>
            <div
              class="flex items-center justify-between text-xs text-gray-500"
            >
              <div class="flex items-center gap-1">
                <Calendar class="w-3 h-3" />
                {{ notice.date }}
              </div>
              <div class="flex items-center gap-1">
                <TrendingUp class="w-3 h-3" />
                {{ notice.views }}
              </div>
            </div>
          </div>
        </div>

        <div
          v-if="filteredNotices.length === 0"
          class="border-2 border-dashed rounded-lg p-8 text-center"
        >
          <Bell class="w-12 h-12 text-gray-300 mx-auto mb-3" />
          <p class="text-gray-500">검색 결과가 없습니다</p>
        </div>
      </div>

      <!-- Notice Detail -->
      <div class="lg:col-span-2">
        <div
          v-if="selectedNotice"
          class="bg-white rounded-lg shadow-lg sticky top-4 overflow-hidden"
        >
          <div
            class="bg-gradient-to-r from-blue-50 via-purple-50 to-pink-50 border-b border-purple-100 p-6"
          >
            <div class="flex items-start justify-between gap-4 mb-4">
              <span
                class="border-2 flex items-center gap-1.5 px-3 py-1.5 rounded-full shadow-sm font-semibold text-sm"
                :class="getCategoryColor(selectedNotice.category)"
              >
                <component
                  :is="getCategoryIcon(selectedNotice.category)"
                  class="w-4 h-4"
                />
                {{ selectedNotice.category }}
              </span>
              <span
                v-if="selectedNotice.isNew"
                class="bg-gradient-to-r from-red-500 to-pink-500 text-white border-0 px-3 py-1.5 rounded-full shadow-md animate-pulse text-xs font-bold"
              >
                ✨ NEW
              </span>
            </div>
            <h2 class="text-2xl font-bold leading-relaxed mb-4">
              {{ selectedNotice.title }}
            </h2>
            <div
              class="flex flex-wrap items-center gap-3 text-sm text-gray-600"
            >
              <div
                class="flex items-center gap-1.5 bg-white/70 px-3 py-1.5 rounded-full"
              >
                <Calendar class="w-4 h-4 text-blue-500" />
                <span>{{ selectedNotice.date }}</span>
              </div>
              <div
                class="flex items-center gap-1.5 bg-white/70 px-3 py-1.5 rounded-full"
              >
                <TrendingUp class="w-4 h-4 text-purple-500" />
                <span>조회수 {{ selectedNotice.views }}</span>
              </div>
              <div
                v-if="selectedNotice.isPinned"
                class="flex items-center gap-1.5 bg-orange-100 text-orange-700 px-3 py-1.5 rounded-full font-medium"
              >
                <Pin class="w-4 h-4" />
                <span>고정됨</span>
              </div>
            </div>
          </div>
          <div class="p-6">
            <div class="prose max-w-none">
              <p
                class="whitespace-pre-line text-gray-700 leading-relaxed text-base"
              >
                {{ selectedNotice.content }}
              </p>
            </div>
          </div>
        </div>

        <div
          v-else
          class="border-2 border-dashed h-full rounded-3xl overflow-hidden bg-white"
        >
          <div
            class="flex flex-col items-center justify-center p-12 h-full min-h-[400px]"
          >
            <div
              class="w-24 h-24 bg-gradient-to-br from-blue-100 via-purple-100 to-pink-100 rounded-3xl flex items-center justify-center mb-6 shadow-lg transform hover:scale-105 transition-transform duration-300"
            >
              <ChevronRight class="w-12 h-12 text-purple-600" />
            </div>
            <p class="text-gray-500 text-center leading-relaxed">
              왼쪽 목록에서 공지사항을 선택하면<br />
              자세한 내용을 확인할 수 있습니다
            </p>
          </div>
        </div>
      </div>
    </div>

    <!-- Write Dialog -->
    <Modal
      :isOpen="isWriteDialogOpen"
      title="공지사항 작성"
      maxWidth="max-w-2xl"
      @close="isWriteDialogOpen = false"
    >
      <div class="grid grid-cols-2 gap-4">
        <div class="col-span-2">
          <label class="block text-sm font-medium text-gray-700 mb-1"
            >제목</label
          >
          <input
            v-model="formTitle"
            placeholder="공지사항 제목"
            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
          />
        </div>
        <div class="col-span-2">
          <label class="block text-sm font-medium text-gray-700 mb-1"
            >내용</label
          >
          <textarea
            v-model="formContent"
            placeholder="공지사항 내용"
            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500 h-40"
          ></textarea>
        </div>
        <div class="col-span-2">
          <label class="block text-sm font-medium text-gray-700 mb-1"
            >카테고리</label
          >
          <select
            v-model="formCategory"
            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-purple-500"
          >
            <option value="업데이트">업데이트</option>
            <option value="점검">점검</option>
            <option value="이벤트">이벤트</option>
            <option value="안내">안내</option>
            <option value="긴급">긴급</option>
          </select>
        </div>
        <div class="col-span-2">
          <div
            class="flex items-center gap-3 p-4 border rounded-lg hover:bg-gray-50 transition-colors"
          >
            <input
              type="checkbox"
              id="isPinned"
              v-model="formIsPinned"
              class="w-4 h-4 text-purple-600 rounded focus:ring-purple-500"
            />
            <label
              for="isPinned"
              class="flex items-center gap-2 cursor-pointer flex-1"
            >
              <Pin class="w-4 h-4 text-orange-500" />
              <div>
                <p class="font-medium">상단 고정</p>
                <p class="text-xs text-gray-500">
                  이 공지사항을 목록 상단에 고정합니다
                </p>
              </div>
            </label>
          </div>
        </div>
      </div>
      <div class="flex justify-end gap-2 mt-6">
        <button
          @click="isWriteDialogOpen = false"
          class="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50"
        >
          취소
        </button>
        <button
          @click="handleSubmit"
          class="px-4 py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-md hover:from-blue-600 hover:to-purple-700"
        >
          작성
        </button>
      </div>
    </Modal>
  </div>
</template>
