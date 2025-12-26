<script setup lang="ts">
import {
  BookOpen,
  Map,
  Users,
  Bell,
  ChevronRight,
  Sparkles,
  Heart,
  MessageCircle,
  GitFork,
  Calendar,
  MapPin,
  Search,
  ArrowRight,
  Check,
  Zap,
  Layout,
  MousePointer2,
  UserPlus
} from "lucide-vue-next";
import { useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";

const router = useRouter();
const userStore = useUserStore();
const emit = defineEmits(["navigate"]);

const handleStartPlanner = () => {
  if (userStore.isLoggedIn) {
    router.push("/planner/create");
  } else {
    emit("navigate", "login");
  }
};
</script>

<template>
  <div class="min-h-screen bg-slate-50 pb-32 no-select" style="-webkit-user-select: none; user-select: none;">
    <!-- Hero Header -->
    <div class="bg-slate-900 pt-24 pb-40 px-4 relative overflow-hidden">
      <div class="absolute top-0 right-0 w-96 h-96 bg-sky-500/10 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2"></div>
      <div class="absolute bottom-0 left-0 w-96 h-96 bg-indigo-500/10 rounded-full blur-3xl translate-y-1/2 -translate-x-1/2"></div>
      
      <div class="max-w-4xl mx-auto text-center relative z-10">
        <span class="inline-block py-1 px-3 rounded-full bg-white/10 backdrop-blur-md border border-white/20 text-[10px] font-black tracking-[0.2em] uppercase mb-6 text-sky-400">
          TripPick Tutorial
        </span>
        <h1 class="text-5xl md:text-7xl font-black text-white mb-8 tracking-tighter">
          TripPick <span class="text-sky-400">사용 가이드</span>
        </h1>
        <p class="text-lg md:text-xl text-slate-400 font-medium leading-relaxed max-w-2xl mx-auto break-keep">
          AI가 설계하고 커뮤니티가 완성하는 똑똑한 여행 플래너,<br/>
          TripPick의 모든 기능을 5분 만에 마스터해보세요.
        </p>
      </div>
    </div>

    <!-- Main Content -->
    <div class="max-w-6xl mx-auto px-4 -mt-24 relative z-20">
      
      <!-- 1. AI Planning Guide -->
      <section class="bg-white rounded-[3rem] shadow-2xl border border-slate-100 overflow-hidden mb-20">
        <div class="grid grid-cols-1 lg:grid-cols-2">
          <div class="p-12 lg:p-20 flex flex-col justify-center">
            <div class="flex items-center gap-3 mb-8">
              <div class="p-3 bg-sky-50 rounded-2xl text-sky-600">
                <Sparkles class="w-8 h-8" />
              </div>
              <h2 class="text-3xl font-black text-slate-900 tracking-tight">AI 코스 추천받기</h2>
            </div>
            <div class="space-y-8">
              <div class="flex gap-5">
                <div class="w-10 h-10 rounded-xl bg-slate-900 text-white flex items-center justify-center font-black shrink-0 shadow-lg">1</div>
                <div>
                  <h4 class="text-lg font-black text-slate-900 mb-2">간단한 정보 입력</h4>
                  <p class="text-slate-500 font-medium leading-relaxed">어디로, 누구와, 얼마 동안 떠날지 알려주세요. AI가 당신의 스타일을 분석합니다.</p>
                </div>
              </div>
              <div class="flex gap-5">
                <div class="w-10 h-10 rounded-xl bg-slate-900 text-white flex items-center justify-center font-black shrink-0 shadow-lg">2</div>
                <div>
                  <h4 class="text-lg font-black text-slate-900 mb-2">AI로 설계되는 계획</h4>
                  <p class="text-slate-500 font-medium leading-relaxed">사용자가 원하는 내용과 검증된 핫플레이스를 포함하여 완벽한 일정이 자동으로 생성됩니다.</p>
                </div>
              </div>
              <div class="flex gap-5">
                <div class="w-10 h-10 rounded-xl bg-slate-900 text-white flex items-center justify-center font-black shrink-0 shadow-lg">3</div>
                <div>
                  <h4 class="text-lg font-black text-slate-900 mb-2">에디터로 바로 연동</h4>
                  <p class="text-slate-500 font-medium leading-relaxed">생성된 코스는 보관함에 저장되거나 에디터에서 자유롭게 수정할 수 있습니다.</p>
                </div>
              </div>
            </div>
          </div>
          <div class="bg-slate-900 p-12 lg:p-20 flex items-center justify-center relative overflow-hidden">
            <!-- 시각적 모형 (AI 모달 느낌) -->
            <div class="w-full bg-white/5 backdrop-blur-xl border border-white/10 rounded-3xl p-8 shadow-2xl relative z-10">
              <div class="h-2 w-32 bg-sky-500 rounded-full mb-6"></div>
              <div class="space-y-4">
                <div class="h-12 w-full bg-white/10 rounded-xl border border-white/5 flex items-center px-4"><div class="w-3 h-3 rounded-full bg-sky-400 mr-3"></div><div class="h-2 w-24 bg-white/20 rounded-full"></div></div>
                <div class="h-12 w-full bg-white/10 rounded-xl border border-white/5 flex items-center px-4"><div class="w-3 h-3 rounded-full bg-sky-400 mr-3"></div><div class="h-2 w-32 bg-white/20 rounded-full"></div></div>
                <div class="h-12 w-full bg-white/10 rounded-xl border border-white/5 flex items-center px-4"><div class="w-3 h-3 rounded-full bg-sky-400 mr-3"></div><div class="h-2 w-20 bg-white/20 rounded-full"></div></div>
              </div>
              <div class="mt-8 h-14 w-full bg-sky-500 rounded-2xl flex items-center justify-center font-black text-white shadow-xl shadow-sky-900/50">Designing Plan...</div>
            </div>
            <Zap class="absolute top-10 right-10 w-32 h-32 text-white/5 rotate-12" />
          </div>
        </div>
      </section>

      <!-- 2. Collaborative Editing Guide (NEW) -->
      <section class="bg-white rounded-[3rem] shadow-2xl border border-slate-100 overflow-hidden mb-20">
        <div class="grid grid-cols-1 lg:grid-cols-2">
          <div class="bg-slate-50 p-12 lg:p-20 flex items-center justify-center relative overflow-hidden">
            <!-- 협업 모형 UI -->
            <div class="space-y-4 w-full max-w-sm relative z-10">
              <div class="flex -space-x-3 mb-6">
                <div class="w-12 h-12 rounded-full border-4 border-white bg-blue-500 flex items-center justify-center text-white font-black text-xs shadow-lg">Me</div>
                <div class="w-12 h-12 rounded-full border-4 border-white bg-emerald-500 flex items-center justify-center text-white font-black text-xs shadow-lg animate-bounce">Friend</div>
                <div class="w-12 h-12 rounded-full border-4 border-white bg-slate-200 flex items-center justify-center text-slate-400 shadow-lg"><UserPlus class="w-5 h-5" /></div>
              </div>
              <div class="p-5 bg-white rounded-2xl shadow-xl border border-slate-100 flex items-center justify-between">
                <div class="flex items-center gap-3">
                  <div class="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></div>
                  <span class="text-sm font-black text-slate-900">친구와 실시간 동기화 중</span>
                </div>
                <Users class="w-5 h-5 text-slate-300" />
              </div>
            </div>
            <!-- 배경 데코 -->
            <div class="absolute -top-10 -left-10 w-40 h-40 bg-indigo-500/5 rounded-full blur-3xl"></div>
          </div>
          <div class="p-12 lg:p-20 flex flex-col justify-center">
            <div class="flex items-center gap-3 mb-8">
              <div class="p-3 bg-indigo-50 rounded-2xl text-indigo-600">
                <Users class="w-8 h-8" />
              </div>
              <h2 class="text-3xl font-black text-slate-900 tracking-tight">함께 만드는 여행 일정</h2>
            </div>
            <p class="text-lg text-slate-600 font-medium mb-10 leading-relaxed break-keep">TripPick은 혼자가 아닌, 소중한 사람들과 함께 계획을 세울 수 있는 협업 기능을 제공합니다.</p>
            <ul class="space-y-6">
              <li class="flex gap-4">
                <div class="w-6 h-6 rounded-full bg-indigo-100 text-indigo-600 flex items-center justify-center shrink-0 mt-1"><Check class="w-4 h-4" /></div>
                <div>
                  <h5 class="font-black text-slate-900 mb-1">멤버 초대 및 관리</h5>
                  <p class="text-sm text-slate-500">에디터 상단의 사람 아이콘을 클릭하여 아이디로 친구를 초대하여 함께 계획 할 수 있습니다.</p>
                </div>
              </li>
              <li class="flex gap-4">
                <div class="w-6 h-6 rounded-full bg-indigo-100 text-indigo-600 flex items-center justify-center shrink-0 mt-1"><Check class="w-4 h-4" /></div>
                <div>
                  <h5 class="font-black text-slate-900 mb-1">실시간 자동 동기화</h5>
                  <p class="text-sm text-slate-500">누군가 장소를 추가하거나 제목을 수정하면, 접속 중인 모든 멤버의 화면에 즉시 반영됩니다.</p>
                </div>
              </li>
            </ul>
          </div>
        </div>
      </section>

      <!-- 3. Community & Fork Guide -->
      <section class="bg-white rounded-[3rem] shadow-2xl border border-slate-100 overflow-hidden mb-20">
        <div class="grid grid-cols-1 lg:grid-cols-2">
          <div class="order-2 lg:order-1 bg-slate-50 p-12 lg:p-20 flex items-center justify-center relative">
            <!-- 커뮤니티 카드 모형 -->
            <div class="grid grid-cols-2 gap-4 w-full max-w-sm">
              <div class="bg-white p-4 rounded-2xl shadow-md border border-slate-100">
                <div class="h-24 bg-slate-100 rounded-xl mb-3 overflow-hidden flex items-center justify-center"><MapPin class="w-8 h-8 text-slate-200" /></div>
                <div class="h-2 w-full bg-slate-100 rounded-full mb-2"></div>
                <div class="h-2 w-2/3 bg-slate-50 rounded-full"></div>
              </div>
              <div class="bg-white p-4 rounded-2xl shadow-xl border-2 border-slate-900 transform -translate-y-4">
                <div class="h-24 bg-slate-900 rounded-xl mb-3 flex items-center justify-center"><GitFork class="w-8 h-8 text-sky-400" /></div>
                <div class="h-2 w-full bg-slate-200 rounded-full mb-2"></div>
                <div class="h-2 w-2/3 bg-slate-100 rounded-full"></div>
              </div>
            </div>
            <MousePointer2 class="absolute bottom-20 right-20 w-12 h-12 text-slate-900 fill-white" />
          </div>
          <div class="order-1 lg:order-2 p-12 lg:p-20 flex flex-col justify-center">
            <div class="flex items-center gap-3 mb-8">
              <div class="p-3 bg-rose-50 rounded-2xl text-rose-600">
                <GitFork class="w-8 h-8" />
              </div>
              <h2 class="text-3xl font-black text-slate-900 tracking-tight">커뮤니티와 Fork</h2>
            </div>
            <p class="text-lg text-slate-600 font-medium mb-10 leading-relaxed break-keep">다른 여행자들의 실제 코스를 둘러보고, 마음에 드는 일정은 내 보관함으로 그대로 가져오세요.</p>
            <ul class="space-y-5">
              <li class="flex items-center gap-4 text-slate-700 font-bold">
                <div class="w-6 h-6 rounded-full bg-rose-100 text-rose-600 flex items-center justify-center"><Check class="w-4 h-4" /></div>
                클릭 한 번으로 일정 전체 복사 (Fork)
              </li>
              <li class="flex items-center gap-4 text-slate-700 font-bold">
                <div class="w-6 h-6 rounded-full bg-rose-100 text-rose-600 flex items-center justify-center"><Check class="w-4 h-4" /></div>
                #태그 클릭으로 연관 장소 실시간 검색
              </li>
              <li class="flex items-center gap-4 text-slate-700 font-bold">
                <div class="w-6 h-6 rounded-full bg-rose-100 text-rose-600 flex items-center justify-center"><Check class="w-4 h-4" /></div>
                좋아요와 댓글로 정보 공유 및 소통
              </li>
            </ul>
          </div>
        </div>
      </section>

      <!-- 3. My Journey & Management -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-8 mb-20">
        <div class="lg:col-span-2 bg-white rounded-[3rem] p-12 lg:p-16 border border-slate-100 shadow-xl">
          <div class="flex items-center gap-3 mb-8">
            <div class="p-3 bg-indigo-50 rounded-2xl text-indigo-600">
              <Layout class="w-8 h-8" />
            </div>
            <h2 class="text-3xl font-black text-slate-900 tracking-tight">나의 보관함 관리</h2>
          </div>
          <p class="text-lg text-slate-600 font-medium mb-10 break-keep">계획이 많아져도 걱정 마세요. 강력한 검색과 정렬 기능이 준비되어 있습니다.</p>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div class="p-6 bg-slate-50 rounded-3xl border border-slate-100 shadow-inner">
              <div class="flex items-center gap-3 mb-4">
                <Search class="w-5 h-5 text-indigo-600" />
                <span class="font-black text-slate-900">똑똑한 검색</span>
              </div>
              <p class="text-sm text-slate-500 font-medium leading-relaxed">제목이나 설명에 포함된 키워드로 원하는 계획을 즉시 찾을 수 있습니다.</p>
            </div>
            <div class="p-6 bg-slate-50 rounded-3xl border border-slate-100 shadow-inner">
              <div class="flex items-center gap-3 mb-4">
                <ChevronRight class="w-5 h-5 text-indigo-600 rotate-90" />
                <span class="font-black text-slate-900">다양한 정렬</span>
              </div>
              <p class="text-sm text-slate-500 font-medium leading-relaxed">최신순, 가나다순 정렬을 통해 보관함을 깔끔하게 유지하세요.</p>
            </div>
          </div>
        </div>
        <div class="bg-slate-900 rounded-[3rem] p-12 flex flex-col justify-between text-white shadow-2xl relative overflow-hidden">
          <div class="relative z-10">
            <h3 class="text-2xl font-black mb-4 tracking-tighter">준비되셨나요?</h3>
            <p class="text-slate-400 font-medium leading-relaxed mb-10">지금 바로 당신의 첫 번째 <span class="text-sky-400">Pick</span>을 시작해보세요.</p>
          </div>
          <button @click="handleStartPlanner" class="relative z-10 w-full py-5 bg-white text-slate-900 rounded-2xl font-black text-lg hover:bg-sky-400 hover:text-white transition-all duration-300 flex items-center justify-center gap-3 group">
            플래너 시작하기
            <ArrowRight class="w-5 h-5 group-hover:translate-x-2 transition-transform" />
          </button>
          <!-- Decoration -->
          <div class="absolute -bottom-10 -right-10 w-40 h-40 bg-sky-500/20 rounded-full blur-2xl"></div>
        </div>
      </div>

      <!-- FAQ / Support -->
      <div class="bg-white rounded-[3rem] p-12 border border-slate-100 text-center shadow-sm">
        <h3 class="text-xl font-black text-slate-900 mb-2">도움이 더 필요하신가요?</h3>
        <p class="text-slate-500 font-medium mb-8">TripPick 고객 지원팀은 항상 열려있습니다.</p>
        <div class="inline-flex items-center gap-2 px-6 py-3 bg-slate-50 rounded-2xl border border-slate-100 font-black text-slate-700">
          <Bell class="w-4 h-4 text-sky-500" />
          2025trippick@gmail.com
        </div>
      </div>

    </div>
  </div>
</template>

<style scoped>
.animate-progress-indefinite {
  width: 100%;
  animation: progress-indefinite 1.5s infinite linear;
  transform-origin: 0% 50%;
}

@keyframes progress-indefinite {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

.no-select {
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  user-select: none;
}
</style>
