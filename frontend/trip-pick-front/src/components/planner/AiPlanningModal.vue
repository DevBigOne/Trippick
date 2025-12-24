<template>
  <div
    class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-60 backdrop-blur-sm"
    @click.self="$emit('close')"
  >
    <div
      class="bg-white rounded-3xl w-full max-w-2xl overflow-hidden shadow-2xl transform transition-all flex flex-col max-h-[90vh]"
    >
      <!-- Header -->
      <div
        class="px-8 py-6 border-b border-gray-100 flex justify-between items-center bg-white"
      >
        <div>
          <h3 class="text-2xl font-bold text-gray-900 flex items-center gap-2">
            <Sparkles class="w-8 h-8 text-yellow-500" /> AI 여행 플래너
          </h3>
          <p class="text-sm text-gray-500 mt-1" v-if="step === 1">
            여행 취향을 알려주시면 딱 맞는 코스를 짜드릴게요.
          </p>
        </div>
        <button
          @click="$emit('close')"
          class="text-gray-400 hover:text-gray-600 transition-colors"
        >
          <X class="w-6 h-6" />
        </button>
      </div>

      <!-- Body -->
      <div class="p-8 overflow-y-auto custom-scrollbar flex-1">
        <!-- STEP 1: 입력 폼 -->
        <div v-if="step === 1" class="space-y-8">
          <!-- 1. 여행지 -->
          <div class="space-y-3">
            <label class="block text-sm font-bold text-gray-700"
              >어디로 떠나시나요?</label
            >
            <!-- Region Selection Grid -->
            <div class="space-y-4">
              <!-- Sido Grid -->
              <div class="grid grid-cols-4 sm:grid-cols-5 gap-2">
                <button
                  v-for="sido in sidos"
                  :key="sido.code"
                  @click="handleSidoClick(sido)"
                  :class="[
                    'py-2 rounded-lg text-sm transition-all border',
                    selectedSidoCode === sido.code
                      ? 'bg-blue-600 text-white border-blue-600 font-bold shadow-md'
                      : 'bg-white text-gray-700 border-gray-200 hover:bg-gray-100',
                  ]"
                >
                  {{ sido.name }}
                </button>
              </div>

              <!-- Gugun Grid (Conditional) -->
              <div
                v-if="selectedSidoCode"
                class="mt-4 p-4 bg-gray-50 rounded-xl border border-gray-100 animate-fade-in-down"
              >
                <div
                  class="flex items-center gap-2 mb-3 text-sm font-bold text-gray-700"
                >
                  <MapPin class="w-4 h-4 text-blue-500" />
                  <span
                    >{{ selectedSidoName }} 상세 지역 선택 (선택 안함
                    가능)</span
                  >
                </div>

                <div
                  v-if="guguns.length > 0"
                  class="grid grid-cols-3 sm:grid-cols-4 gap-2 max-h-40 overflow-y-auto custom-scrollbar pr-1"
                >
                  <button
                    v-for="gugun in guguns"
                    :key="gugun.code"
                    @click="handleGugunClick(gugun)"
                    :class="[
                      'py-1.5 px-2 rounded-md text-xs transition-all border break-keep',
                      selectedGugunCode === gugun.code
                        ? 'bg-blue-100 text-blue-700 border-blue-200 font-bold'
                        : 'bg-white text-gray-600 border-gray-200 hover:bg-gray-100',
                    ]"
                  >
                    {{ gugun.name }}
                  </button>
                </div>
                <div
                  v-else-if="isGugunLoading"
                  class="text-xs text-gray-400 py-4 text-center"
                >
                  잠시만 기다려주세요...
                </div>
                <div v-else class="text-xs text-gray-400 py-2">
                  상세 지역 정보가 없습니다.
                </div>
              </div>

              <!-- Selected Display -->
              <div v-if="form.destination" class="mt-2 text-right">
                <span
                  class="inline-flex items-center gap-1 px-3 py-1 bg-gray-900 text-white text-sm rounded-full"
                >
                  <MapPin class="w-3 h-3" /> {{ form.destination }}
                </span>
              </div>
            </div>
          </div>

          <!-- 2. 여행 기간 -->
          <div class="space-y-3">
            <label class="block text-sm font-bold text-gray-700"
              >얼마나 머무르세요?</label
            >
            <div class="grid grid-cols-3 gap-3">
              <button
                v-for="day in [1, 2, 3, 4, 5]"
                :key="day"
                @click="form.duration = day"
                :class="[
                  'py-3 rounded-xl border-2 font-medium transition-all duration-200',
                  form.duration === day
                    ? 'border-blue-500 bg-blue-50 text-blue-700'
                    : 'border-gray-100 text-gray-600 hover:border-gray-200 hover:bg-gray-50',
                ]"
              >
                {{ day }}박 {{ day + 1 }}일
              </button>
              <div class="relative flex items-center">
                <input
                  v-model.number="form.duration"
                  type="number"
                  min="1"
                  max="10"
                  placeholder="직접 입력"
                  class="w-full h-full px-3 text-center border-2 border-gray-100 rounded-xl focus:border-blue-500 focus:ring-0 text-sm transition-colors"
                  :class="{ 'border-blue-500 bg-blue-50': form.duration > 5 }"
                />
                <span class="absolute right-3 text-xs text-gray-500">박</span>
              </div>
            </div>
          </div>

          <!-- 3. 누구와 -->
          <div class="space-y-3">
            <label class="block text-sm font-bold text-gray-700"
              >누구와 함께하시나요?</label
            >
            <div class="flex flex-wrap gap-2">
              <button
                v-for="comp in companionsList"
                :key="comp.value"
                @click="form.companions = comp.value"
                :class="[
                  'px-4 py-2 rounded-full text-sm font-medium border transition-all duration-200 flex items-center gap-2',
                  form.companions === comp.value
                    ? 'bg-gray-900 text-white border-transparent shadow-lg transform scale-105'
                    : 'bg-white text-gray-600 border-gray-200 hover:border-gray-400',
                ]"
              >
                <component :is="comp.icon" class="w-4 h-4" /> {{ comp.label }}
              </button>
            </div>
          </div>

          <!-- 4. 여행 스타일 -->
          <div class="space-y-3">
            <label class="block text-sm font-bold text-gray-700"
              >어떤 여행을 원하세요? (다중 선택)</label
            >
            <div class="flex flex-wrap gap-2">
              <button
                v-for="tag in styleList"
                :key="tag"
                @click="toggleStyle(tag)"
                :class="[
                  'px-4 py-2 rounded-full text-sm font-medium border transition-all duration-200',
                  form.style.includes(tag)
                    ? 'bg-blue-100 text-blue-700 border-blue-200 font-bold'
                    : 'bg-white text-gray-600 border-gray-200 hover:bg-gray-50',
                ]"
              >
                #{{ tag }}
              </button>
            </div>
          </div>
        </div>

        <!-- STEP 2: 로딩 화면 -->
        <div
          v-if="step === 2"
          class="flex flex-col items-center justify-center py-12 space-y-8"
        >
          <div class="relative w-32 h-32">
            <!-- Simple CSS Spinner/Pulse -->
            <div
              class="absolute inset-0 rounded-full bg-blue-100 animate-ping opacity-75"
            ></div>
            <div
              class="relative w-full h-full rounded-full bg-white flex items-center justify-center border-4 border-blue-50 shadow-inner"
            >
              <Bot class="w-16 h-16 text-blue-500 animate-bounce" />
            </div>
          </div>
          <div class="text-center space-y-2">
            <h3 class="text-xl font-bold text-gray-900">
              {{ form.destination }} 여행 코스를 만들고 있어요!
            </h3>
            <p class="text-gray-500 text-sm animate-pulse">
              AI가 최적의 동선과 맛집을 찾고 있습니다... (약 10초 소요)
            </p>
          </div>
          <!-- 진행 팁 -->
          <div class="bg-gray-50 rounded-lg p-4 text-center w-full max-w-sm">
            <p class="text-xs text-gray-500">
              💡 Tip: 생성된 일정은 자유롭게 수정할 수 있어요.
            </p>
          </div>
        </div>

        <!-- STEP 3: 결과 미리보기 -->
        <div v-if="step === 3 && result" class="space-y-6">
          <div class="text-center mb-6">
            <h2 class="text-2xl font-bold text-gray-900 mb-2">
              {{ result.title }}
            </h2>
            <p class="text-gray-600">{{ result.description }}</p>
          </div>

          <!-- 간략 타임라인 -->
          <div class="space-y-6 relative border-l-2 border-gray-100 ml-4 pl-8">
            <div
              v-for="day in result.days"
              :key="day.dayNumber"
              class="relative"
            >
              <!-- Day Badge -->
              <div
                class="absolute -left-11 top-0 w-6 h-6 rounded-full bg-blue-500 text-white text-xs flex items-center justify-center font-bold"
              >
                {{ day.dayNumber }}
              </div>
              <h4 class="font-bold text-gray-800 mb-2">
                Day {{ day.dayNumber }} - {{ day.title }}
              </h4>
              <div class="space-y-2">
                <div
                  v-for="(place, idx) in day.places"
                  :key="idx"
                  class="bg-gray-50 p-3 rounded-lg flex items-start gap-3 text-sm group hover:bg-blue-50 transition-colors"
                >
                  <span class="mt-0.5 text-xs font-bold text-blue-500 w-4">{{
                    idx + 1
                  }}</span>
                  <div>
                    <div
                      class="font-medium text-gray-900 flex items-center gap-1"
                    >
                      {{ place.name }}
                      <!-- 실제 DB 매핑 여부 표시 -->
                      <span
                        v-if="place.contentId"
                        class="text-[10px] bg-green-100 text-green-700 px-1 rounded"
                        >지도 연동됨</span
                      >
                    </div>
                    <p class="text-xs text-gray-500">{{ place.memo }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Footer Buttons -->
      <div
        class="p-6 border-t border-gray-100 bg-gray-50 flex justify-end gap-3"
        v-if="step !== 2"
      >
        <button
          v-if="step === 3"
          @click="step = 1"
          class="px-6 py-3 rounded-xl font-medium text-gray-600 hover:bg-gray-200 transition-colors"
        >
          다시 입력
        </button>

        <button
          @click="handleNext"
          class="px-8 py-3 rounded-xl font-bold text-white bg-gray-900 hover:bg-black shadow-lg hover:shadow-xl transition-all flex items-center gap-2 transform active:scale-95"
          :disabled="!isValid"
          :class="{ 'opacity-50 cursor-not-allowed': !isValid }"
        >
          <span v-if="step === 1">여행 코스 생성하기</span>
          <span v-else>이대로 적용하기</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted } from "vue";
import {
  generateItinerary,
  type AiItineraryRequest,
  type AiItineraryResponse,
} from "@/api/ai";
import { listSidos, listGuguns } from "@/api/attraction"; // Import API
import {
  Sparkles,
  Bot,
  Users,
  Heart,
  Tent,
  UserPlus,
  Baby,
  User,
  X,
  MapPin, // New Icon
  ChevronRight,
} from "lucide-vue-next";

const emit = defineEmits(["close", "apply"]);

const step = ref(1);
const form = reactive({
  destination: "",
  duration: 2, // 기본 2박
  companions: "친구",
  style: [] as string[],
});

const result = ref<AiItineraryResponse | null>(null);

// Region Selection State
const sidos = ref<any[]>([]);
const guguns = ref<any[]>([]);
const selectedSidoCode = ref<number | null>(null);
const selectedSidoName = ref<string>("");
const selectedGugunCode = ref<number | null>(null);
const selectedGugunName = ref<string>("");
const isGugunLoading = ref(false);

// Load Sidos on Mount
onMounted(async () => {
  try {
    const { data } = await listSidos();
    if (Array.isArray(data)) {
      sidos.value = data;
    } else if (data.data && Array.isArray(data.data)) {
      sidos.value = data.data; // Fallback just in case
    }
  } catch (e) {
    console.error("Failed to load sidos", e);
  }
});

const handleSidoClick = async (sido: any) => {
  // Toggle check: if same clicked, reset
  if (selectedSidoCode.value === sido.code) {
    resetRegionSelection();
    return;
  }

  selectedSidoCode.value = sido.code;
  selectedSidoName.value = sido.name;
  selectedGugunCode.value = null;
  selectedGugunName.value = "";
  guguns.value = [];
  isGugunLoading.value = true;

  // Auto update destination text
  updateDestinationText();

  try {
    const { data } = await listGuguns(sido.code);
    if (Array.isArray(data)) {
      guguns.value = data;
    } else if (data.data && Array.isArray(data.data)) {
      guguns.value = data.data;
    }
  } catch (e) {
    console.error("Failed to load guguns", e);
  } finally {
    isGugunLoading.value = false;
  }
};

const handleGugunClick = (gugun: any) => {
  if (selectedGugunCode.value === gugun.code) {
    selectedGugunCode.value = null;
    selectedGugunName.value = "";
  } else {
    selectedGugunCode.value = gugun.code;
    selectedGugunName.value = gugun.name;
  }
  updateDestinationText();
};

const resetRegionSelection = () => {
  selectedSidoCode.value = null;
  selectedSidoName.value = "";
  selectedGugunCode.value = null;
  selectedGugunName.value = "";
  guguns.value = [];
  form.destination = "";
};

const updateDestinationText = () => {
  if (selectedGugunName.value) {
    form.destination = `${selectedSidoName.value} ${selectedGugunName.value}`;
  } else {
    form.destination = selectedSidoName.value;
  }
};

// Options - Icon Component mapping
const companionsList = [
  { value: "친구", label: "친구", icon: Users },
  { value: "연인", label: "연인", icon: Heart },
  { value: "가족", label: "가족", icon: Tent }, // Tent or UsersRound
  { value: "부모님", label: "부모님", icon: UserPlus },
  { value: "아이", label: "아이", icon: Baby },
  { value: "혼자", label: "혼자", icon: User },
];

const styleList = [
  "힐링",
  "맛집",
  "핫플",
  "자연",
  "액티비티",
  "문화/예술",
  "여유롭게",
  "타이트하게",
];

// Validation
const isValid = computed(() => {
  if (step.value === 1) {
    return form.destination.trim().length > 0 && form.duration > 0;
  }
  return true; // Step 3 결과 확인 단계에서는 항상 활성화
});

// Methods
const toggleStyle = (tag: string) => {
  if (form.style.includes(tag)) {
    form.style = form.style.filter((t) => t !== tag);
  } else {
    // 최대 5개까지만 선택 가능하게 제한하면 좋음
    if (form.style.length < 5) form.style.push(tag);
  }
};

const focusNext = () => {
  // 간단히 다음 요소 포커스 로직 구현 가능하나 생략
};

const handleNext = async () => {
  if (step.value === 1) {
    // API 호출 시작
    step.value = 2;
    try {
      const requestData: AiItineraryRequest = {
        destination: form.destination,
        duration: Number(form.duration), // 박수(N박) + 1일로 계산하거나, 입력 의도에 따라 조정 필요. 여기선 일단 그대로 보냄
        companions: form.companions,
        style: form.style,
      };

      const { data } = await generateItinerary(requestData);
      result.value = data;
      step.value = 3; // 결과 확인 단계로 이동
    } catch (error) {
      console.error(error);
      alert("여행 코스 생성에 실패했습니다. 다시 시도해주세요.");
      step.value = 1;
    }
  } else if (step.value === 3) {
    // 적용하기
    emit("apply", result.value);
  }
};
</script>

<style scoped>
/* 커스텀 스크롤바 */
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #f1f1f1;
  border-radius: 20px;
}
.custom-scrollbar:hover::-webkit-scrollbar-thumb {
  background-color: #d1d5db;
}
</style>
