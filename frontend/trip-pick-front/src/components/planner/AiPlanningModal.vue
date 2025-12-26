<template>
  <Modal :isOpen="true" @close="$emit('close')" maxWidth="max-w-3xl" :preventBackdropClose="step === 2">
    <div class="flex flex-col max-h-[85vh]">
      <!-- Header -->
      <div class="mb-6 text-center relative">
        <h2 class="text-3xl md:text-4xl font-black tracking-tighter text-slate-900 mb-2">
          AI <span class="text-sky-500">Trip</span> Planner
        </h2>
        <p class="text-slate-500 text-sm font-medium" v-if="step === 1">
          당신의 취향을 분석하여 완벽한 여행 코스를 설계합니다
        </p>
        <p class="text-slate-500 text-sm font-medium" v-else-if="step === 2">
          최적의 여행 계획을 탐색하고 있습니다
        </p>
        <p class="text-slate-500 text-sm font-medium" v-else>
          AI가 제안하는 맞춤형 일정을 확인해보세요
        </p>
      </div>

      <!-- Body -->
      <div class="flex-1 overflow-y-auto custom-scrollbar px-2">
        <!-- STEP 1: 입력 폼 -->
        <div v-if="step === 1" class="space-y-10 py-2">
          <!-- 1. 여행지 -->
          <div class="space-y-4">
            <div class="flex items-center gap-3 mb-2">
              <div class="w-2 h-2 rounded-full bg-sky-500"></div>
              <label class="text-xl font-black text-slate-900 tracking-tight">STEP 01. 어디로 떠나시나요?</label>
            </div>
            
            <div class="space-y-4">
              <!-- Sido Grid -->
              <div class="grid grid-cols-4 sm:grid-cols-6 gap-2">
                <button
                  v-for="sido in sidos"
                  :key="sido.code"
                  @click="handleSidoClick(sido)"
                  :class="[
                    'py-2.5 rounded-xl text-xs font-bold transition-all border break-keep shadow-sm',
                    selectedSidoCode === sido.code
                      ? 'bg-slate-900 text-white border-slate-900 shadow-lg scale-105'
                      : 'bg-white text-slate-600 border-slate-100 hover:border-slate-200 hover:bg-slate-50',
                  ]"
                >
                  {{ sido.name }}
                </button>
              </div>

              <!-- Gugun Grid (Conditional) -->
              <transition name="slide-down">
                <div v-if="selectedSidoCode && (guguns.length > 0 || selectedSidoName.includes('세종'))" class="p-6 bg-slate-50 rounded-[2rem] border border-slate-100 shadow-inner">
                  <div class="flex items-center justify-between mb-4">
                    <div class="flex items-center gap-2 text-xs font-black text-slate-400 uppercase tracking-widest">
                      <MapPin class="w-3 h-3 text-sky-500" />
                      <span>상세 지역 선택</span>
                    </div>
                    <!-- 세종시 안내 문구 -->
                    <span v-if="selectedSidoName.includes('세종')" class="text-[10px] font-bold text-amber-500 animate-pulse">
                      선택이 필요 없는 지역입니다
                    </span>
                  </div>

                  <!-- 일반 지역: 구군 버튼 목록 -->
                  <div v-if="!selectedSidoName.includes('세종') && guguns.length > 0" class="grid grid-cols-3 sm:grid-cols-4 gap-2 max-h-40 overflow-y-auto custom-scrollbar pr-1">
                    <button
                      v-for="gugun in guguns"
                      :key="gugun.code"
                      @click="handleGugunClick(gugun)"
                      :class="[
                        'py-2 px-3 rounded-lg text-xs font-bold transition-all border break-keep',
                        selectedGugunCode === gugun.code
                          ? 'bg-sky-50 text-sky-600 border-sky-200 shadow-sm'
                          : 'bg-white text-slate-500 border-slate-100 hover:border-slate-200',
                      ]"
                    >
                      {{ gugun.name }}
                    </button>
                  </div>

                  <!-- 세종시 전용 메시지 -->
                  <div v-else-if="selectedSidoName.includes('세종')" class="py-4 text-center bg-white rounded-2xl border border-slate-100 shadow-sm">
                    <p class="text-xs text-slate-500 font-bold">
                      현재 세종시는 시군구가 없습니다.<br/>
                      <span class="text-sky-500">선택하실 필요가 없습니다.</span>
                    </p>
                  </div>

                  <div v-else-if="isGugunLoading" class="flex flex-col items-center py-4 space-y-2">
                    <div class="w-4 h-4 border-2 border-sky-500 border-t-transparent rounded-full animate-spin"></div>
                    <span class="text-[10px] text-slate-400 font-bold">로딩 중...</span>
                  </div>
                </div>
              </transition>

              <!-- Selected Display -->
              <div v-if="form.destination" class="flex justify-start">
                <div class="inline-flex items-center gap-3 px-6 py-3 bg-sky-50 text-sky-600 rounded-2xl border border-sky-100 shadow-md animate-in zoom-in-95">
                  <MapPin class="w-5 h-5" />
                  <span class="text-sm md:text-base font-black uppercase tracking-tight">{{ form.destination }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 2. 여행 기간 -->
          <div class="space-y-4">
            <div class="flex items-center gap-3 mb-2">
              <div class="w-2 h-2 rounded-full bg-sky-500"></div>
              <label class="text-xl font-black text-slate-900 tracking-tight">STEP 02. 여행 기간 선택</label>
            </div>
            <div class="grid grid-cols-3 sm:grid-cols-6 gap-3">
              <button
                v-for="day in [1, 2, 3, 4, 5]"
                :key="day"
                @click="form.duration = day"
                :class="[
                  'py-4 rounded-2xl border transition-all font-black text-xs shadow-sm',
                  form.duration === day
                    ? 'bg-slate-900 text-white border-slate-900 shadow-lg scale-105'
                    : 'bg-white text-slate-500 border-slate-100 hover:bg-slate-50',
                ]"
              >
                {{ day }}박 {{ day + 1 }}일
              </button>
              <div class="relative group">
                <input
                  v-model.number="form.duration"
                  type="number"
                  min="1"
                  max="10"
                  class="w-full h-full py-4 text-center border bg-white rounded-2xl focus:outline-none focus:ring-4 focus:ring-sky-500/10 transition-all font-black text-xs text-slate-900 shadow-inner"
                  :class="form.duration > 5 ? 'border-sky-500 ring-4 ring-sky-500/10' : 'border-slate-100'"
                  placeholder="직접"
                />
              </div>
            </div>
          </div>

          <!-- 3. 누구와 -->
          <div class="space-y-4">
            <div class="flex items-center gap-3 mb-2">
              <div class="w-2 h-2 rounded-full bg-sky-500"></div>
              <label class="text-xl font-black text-slate-900 tracking-tight">STEP 03. 누구와 함께하시나요?</label>
            </div>
            <div class="flex flex-wrap gap-3">
              <button
                v-for="comp in companionsList"
                :key="comp.value"
                @click="form.companions = comp.value"
                :class="[
                  'px-6 py-3 rounded-2xl text-xs font-black border transition-all flex items-center gap-2 shadow-sm',
                  form.companions === comp.value
                    ? 'bg-slate-900 text-white border-slate-900 shadow-lg scale-105'
                    : 'bg-white text-slate-500 border-slate-100 hover:bg-slate-50',
                ]"
              >
                <component :is="comp.icon" class="w-4 h-4" /> {{ comp.label }}
              </button>
            </div>
          </div>

          <!-- 4. 여행 스타일 -->
          <div class="space-y-4">
            <div class="flex items-center gap-3 mb-2">
              <div class="w-2 h-2 rounded-full bg-sky-500"></div>
              <label class="text-xl font-black text-slate-900 tracking-tight">STEP 04. 어떤 여행을 원하세요?</label>
            </div>
            <div class="flex flex-wrap gap-2.5">
              <button
                v-for="tag in styleList"
                :key="tag"
                @click="toggleStyle(tag)"
                :class="[
                  'px-5 py-2.5 rounded-xl text-xs font-bold transition-all border shadow-sm',
                  form.style.includes(tag)
                    ? 'bg-sky-50 text-sky-600 border-sky-200'
                    : 'bg-white text-slate-500 border-slate-100 hover:bg-slate-50',
                ]"
              >
                #{{ tag }}
              </button>
            </div>
          </div>
        </div>

        <!-- STEP 2: 로딩 화면 -->
        <div v-if="step === 2" class="flex flex-col items-center justify-center pt-4 pb-16 space-y-6">
          <div class="relative w-32 h-32">
            <!-- 고급스러운 로딩 애니메이션 -->
            <div class="absolute inset-0 rounded-[2.5rem] bg-sky-400/20 animate-pulse"></div>
            <div class="absolute inset-3 rounded-[2rem] bg-sky-400/40 animate-ping opacity-25"></div>
            <div class="relative w-full h-full rounded-[2.5rem] bg-slate-900 flex items-center justify-center shadow-2xl border border-white/10 overflow-hidden">
              <Bot class="w-16 h-12 text-sky-400 animate-bounce" />
              <div class="absolute inset-0 bg-gradient-to-t from-sky-500/20 to-transparent"></div>
            </div>
          </div>
          <div class="text-center space-y-4">
            <h3 class="text-2xl font-black text-slate-900 tracking-tight">
              <span class="text-sky-500">{{ form.destination }}</span> 코스 설계 중
            </h3>
            <div class="flex flex-col items-center space-y-2">
              <p class="text-slate-400 text-sm font-bold animate-pulse">최적의 계획과 숨은 명소를 찾고 있어요...</p>
              <div class="w-48 h-1.5 bg-slate-100 rounded-full overflow-hidden border border-slate-50 shadow-inner">
                <div class="h-full bg-sky-500 rounded-full animate-progress-indefinite"></div>
              </div>
            </div>
          </div>
          <div class="w-full max-w-sm h-20 relative overflow-hidden">
            <transition
              enter-active-class="transition-all duration-500 ease-out absolute w-full"
              enter-from-class="translate-y-full opacity-0"
              enter-to-class="translate-y-0 opacity-100"
              leave-active-class="transition-all duration-500 ease-in absolute w-full"
              leave-from-class="translate-y-0 opacity-100"
              leave-to-class="-translate-y-full opacity-0"
            >
              <div
                :key="currentTipIndex"
                class="absolute inset-0 flex items-center justify-center"
              >
                <div 
                  class="w-full px-6 py-4 rounded-2xl border shadow-inner text-center flex flex-col items-center justify-center gap-1"
                  :class="tips[currentTipIndex].bgClass"
                >
                  <div class="flex items-center gap-1.5 text-[10px] font-black uppercase tracking-widest" :class="tips[currentTipIndex].colorClass">
                    <component :is="tips[currentTipIndex].icon" class="w-3 h-3" />
                    <span>{{ tips[currentTipIndex].type }}</span>
                  </div>
                  <p class="text-[11px] font-bold text-slate-500 break-keep leading-snug">
                    {{ tips[currentTipIndex].text }}
                  </p>
                </div>
              </div>
            </transition>
          </div>
        </div>

        <!-- STEP 3: 결과 미리보기 -->
        <div v-if="step === 3 && result" class="space-y-8 py-4 animate-in fade-in duration-700">
          <div class="bg-slate-900 rounded-[2.5rem] p-10 text-white shadow-2xl shadow-slate-200">
            <span class="inline-block px-3 py-1 rounded-full bg-sky-500 text-white text-[10px] font-black uppercase tracking-widest mb-4">Completed</span>
            <h2 class="text-3xl font-black mb-4 tracking-tighter">{{ result.title }}</h2>
            <p class="text-slate-400 font-medium leading-relaxed">{{ result.description }}</p>
          </div>

          <!-- 타임라인 -->
          <div class="space-y-10 relative">
            <div v-for="day in result.days" :key="day.dayNumber" class="space-y-6">
              <div class="flex items-center gap-4">
                <div class="px-4 py-1.5 bg-slate-900 text-white rounded-full text-xs font-black tracking-widest uppercase shadow-lg">Day {{ day.dayNumber }}</div>
                <h4 class="text-lg font-black text-slate-900 tracking-tight">{{ day.title }}</h4>
                <div class="flex-1 h-px bg-slate-100"></div>
              </div>
              
              <div class="grid grid-cols-1 gap-3 pl-4">
                <div
                  v-for="(place, idx) in day.places"
                  :key="idx"
                  class="group relative bg-white p-5 rounded-2xl border border-slate-100 shadow-sm hover:shadow-xl hover:border-sky-100 transition-all duration-300 flex items-start gap-5"
                >
                  <div class="w-8 h-8 rounded-xl bg-slate-50 flex items-center justify-center text-slate-400 font-black text-xs group-hover:bg-slate-900 group-hover:text-white transition-colors shadow-inner">{{ idx + 1 }}</div>
                  <div class="flex-1">
                    <div class="flex items-center justify-between mb-1">
                      <h5 class="font-black text-slate-900 text-base group-hover:text-sky-600 transition-colors">{{ place.name }}</h5>
                      <span v-if="place.contentId" class="text-[9px] font-black bg-emerald-50 text-emerald-600 px-2 py-0.5 rounded-md border border-emerald-100 shadow-sm">LINKED</span>
                    </div>
                    <p class="text-xs text-slate-500 font-medium leading-relaxed">{{ place.memo }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Footer Buttons -->
      <div class="mt-8 pt-8 border-t border-slate-50 flex gap-3" v-if="step !== 2">
        <button
          v-if="step === 3"
          @click="step = 1"
          class="flex-1 py-4 bg-slate-100 text-slate-500 rounded-2xl font-black text-sm hover:bg-slate-200 transition-all active:scale-95"
        >
          다시 입력하기
        </button>

        <button
          @click="handleNext"
          class="flex-[2] py-4 bg-slate-900 text-white rounded-2xl font-black text-sm shadow-xl shadow-slate-200 hover:bg-slate-800 transition-all flex items-center justify-center gap-2 transform active:scale-95 disabled:opacity-30"
          :disabled="!isValid"
        >
          <span v-if="step === 1">AI 코스 설계 시작</span>
          <span v-else>이 일정으로 적용하기</span>
          <ChevronRight class="w-4 h-4" />
        </button>
      </div>
    </div>
  </Modal>

  <ConfirmModal
    :isOpen="isErrorModalOpen"
    title="오류 발생"
    message="여행 코스 생성에 실패했습니다. 고객센터에 문의해주세요."
    type="danger"
    @close="handleErrorConfirm"
    @confirm="handleErrorConfirm"
  />
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted, onUnmounted } from "vue";
import {
  generateItinerary,
  type AiItineraryRequest,
  type AiItineraryResponse,
} from "@/api/ai";
import { listSidos, listGuguns } from "@/api/attraction";
import Modal from "@/components/Modal.vue";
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
  MapPin, 
  ChevronRight,
  AlertCircle,
  Lightbulb,
} from "lucide-vue-next";
import { useNotificationStore } from "@/stores/notification";
import ConfirmModal from "@/components/ConfirmModal.vue";

const emit = defineEmits(["close", "apply"]);
const notificationStore = useNotificationStore();

const step = ref(1);
const form = reactive({
  destination: "",
  duration: 0, 
  companions: "",
  style: [] as string[],
});

const result = ref<AiItineraryResponse | null>(null);
const isErrorModalOpen = ref(false);

const handleErrorConfirm = () => {
  isErrorModalOpen.value = false;
  step.value = 1; // 1단계로 리셋
  emit("close");  // 모달 닫기 (Gateway 화면으로 복귀)
};


// Rolling Tips Logic
const currentTipIndex = ref(0);
const tips = [
  {
    type: "TIP",
    icon: Lightbulb,
    text: "완성된 일정은 언제든 에디터에서 편집 가능합니다",
    colorClass: "text-sky-500",
    bgClass: "bg-sky-50 border-sky-100",
  },
  {
    type: "NOTICE",
    icon: AlertCircle,
    text: "AI 추천 일정은 참고용입니다. 현지 사정에 따라 변경될 수 있으니 방문 전 확인해주세요.",
    colorClass: "text-amber-500",
    bgClass: "bg-amber-50 border-amber-100",
  },
];

let tipInterval: any = null;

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
  // Start Rolling Tips
  tipInterval = setInterval(() => {
    currentTipIndex.value = (currentTipIndex.value + 1) % tips.length;
  }, 4000);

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

// Clear interval on unmount
onUnmounted(() => {
  if (tipInterval) clearInterval(tipInterval);
});

const handleSidoClick = async (sido: any) => {  // Toggle check: if same clicked, reset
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
  { value: "가족", label: "가족", icon: Tent }, 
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
    if (form.style.length < 5) form.style.push(tag);
  }
};

const handleNext = async () => {
  if (step.value === 1) {
    step.value = 2;
    try {
      const requestData: AiItineraryRequest = {
        destination: form.destination,
        duration: Number(form.duration), 
        companions: form.companions,
        style: form.style,
      };

      const { data } = await generateItinerary(requestData);
      result.value = data;
      step.value = 3; 
    } catch (error) {
      console.error(error);
      isErrorModalOpen.value = true;
    }
  } else if (step.value === 3) {
    emit("apply", result.value);
  }
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background-color: #f1f1f1; border-radius: 20px; }
.custom-scrollbar:hover::-webkit-scrollbar-thumb { background-color: #e2e8f0; }

.animate-progress-indefinite {
  width: 100%;
  animation: progress-indefinite 1.5s infinite linear;
  transform-origin: 0% 50%;
}

@keyframes progress-indefinite {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

.slide-down-enter-active, .slide-down-leave-active { transition: all 0.3s ease-out; }
.slide-down-enter-from, .slide-down-leave-to { opacity: 0; transform: translateY(-10px); }
</style>