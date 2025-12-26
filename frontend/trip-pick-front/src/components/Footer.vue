<script setup lang="ts">
import {
  Map,
  Mail,
  Heart,
  Instagram,
  X,
  Handshake,
  Clock,
  CheckCircle2,
  ShieldCheck,
  FileText,
  Cookie,
  Star,
  TrendingUp,
  AlertCircle,
} from "lucide-vue-next";
import { ref } from "vue";
import Modal from "./Modal.vue";
import { useNotificationStore } from "@/stores/notification";

const emit = defineEmits<{
  (e: "navigate", page: string): void;
}>();

const notificationStore = useNotificationStore();
const currentYear = new Date().getFullYear();
const showEmailModal = ref(false);
const showAboutModal = ref(false);
const showPartnershipModal = ref(false);
const showTermsModal = ref(false);
const showPrivacyModal = ref(false);
const showCookieModal = ref(false);

const handleSocialClick = () => {
  notificationStore.show("서비스 준비 중", "SNS 채널은 현재 준비 중입니다. 곧 만나 뵐게요!", "info");
};
</script>

<template>
  <footer class="bg-slate-950 text-slate-400">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-12 mb-12">
        <!-- About Section -->
        <div>
          <div
            class="flex items-center gap-2 mb-6 cursor-pointer group"
            @click="$emit('navigate', 'home')"
          >
            <h3 class="text-2xl font-black tracking-tighter text-white transition-all group-hover:scale-[1.02]">
              TripPick
            </h3>
          </div>
          <p class="text-sm leading-relaxed mb-6">
            당신의 완벽한 여행을 계획하고, 공유하고, <br />
            함께 만들어가는 여행 플랫폼
          </p>
          <div class="flex items-center gap-3 text-sm font-medium text-slate-300">
            <Mail class="w-4 h-4" />
            <a
              href="#"
              @click.prevent="showEmailModal = true"
              class="hover:text-white transition-colors underline decoration-slate-700 underline-offset-4 hover:decoration-white"
            >
              2025trippick@gmail.com
            </a>
          </div>
        </div>

        <!-- Services -->
        <div>
          <h4 class="text-white font-bold mb-6 text-sm uppercase tracking-wider">Services</h4>
          <ul class="space-y-3 text-sm">
            <li><button @click="$emit('navigate', 'planner')" class="hover:text-white transition-colors text-left">여행 플래너</button></li>
            <li><button @click="$emit('navigate', 'community')" class="hover:text-white transition-colors text-left">커뮤니티</button></li>
            <li><button @click="$emit('navigate', 'home')" class="hover:text-white transition-colors text-left">핫플레이스</button></li>
          </ul>
        </div>

        <!-- Support -->
        <div>
          <h4 class="text-white font-bold mb-6 text-sm uppercase tracking-wider">Support</h4>
          <ul class="space-y-3 text-sm">
            <li><button @click="$emit('navigate', 'NoticePage')" class="hover:text-white transition-colors text-left">공지사항</button></li>
            <li><button @click="$emit('navigate', 'UserGuidePage')" class="hover:text-white transition-colors text-left">사용 가이드</button></li>
            <li><button @click="showEmailModal = true" class="hover:text-white transition-colors text-left">피드백 / 문의하기</button></li>
          </ul>
        </div>

        <!-- Company -->
        <div>
          <h4 class="text-white font-bold mb-6 text-sm uppercase tracking-wider">Company</h4>
          <ul class="space-y-3 text-sm">
            <li><button @click="showAboutModal = true" class="hover:text-white transition-colors text-left">회사 소개</button></li>
            <li><button @click="showPartnershipModal = true" class="hover:text-white transition-colors text-left">파트너십</button></li>
          </ul>
        </div>
      </div>

      <div class="border-t border-slate-800 pt-8 flex flex-col md:flex-row justify-between items-center gap-6">
        <div class="text-sm"><p>© {{ currentYear }} TripPick. All rights reserved.</p></div>
        <div class="flex gap-8 text-sm font-medium">
          <a href="#" class="hover:text-white transition-colors" @click.prevent="showTermsModal = true">이용약관</a>
          <a href="#" class="hover:text-white transition-colors" @click.prevent="showPrivacyModal = true">개인정보처리방침</a>
          <a href="#" class="hover:text-white transition-colors" @click.prevent="showCookieModal = true">쿠키 정책</a>
        </div>
        <div class="flex gap-4">
          <button 
            @click="handleSocialClick"
            class="w-10 h-10 rounded-full flex items-center justify-center bg-slate-800 hover:bg-slate-700 text-slate-400 hover:text-white transition-all shadow-lg"
            title="Instagram"
          >
            <Instagram class="w-5 h-5" />
          </button>
          <button 
            @click="handleSocialClick"
            class="w-10 h-10 rounded-full flex items-center justify-center bg-slate-800 hover:bg-slate-700 text-slate-400 hover:text-white transition-all shadow-lg"
            title="X (Twitter)"
          >
            <X class="w-4 h-4" />
          </button>
        </div>
      </div>
    </div>

    <!-- 회사 소개 모달 -->
    <Modal :isOpen="showAboutModal" @close="showAboutModal = false" maxWidth="max-w-2xl">
      <div class="p-10">
        <div class="text-center mb-12">
          <span class="text-[10px] font-bold text-blue-600 uppercase tracking-[0.3em] mb-4 block">Our Story</span>
          <h2 class="text-4xl font-black text-slate-900 tracking-tighter mb-4">TripPick</h2>
          <div class="w-12 h-1 bg-blue-600 mx-auto rounded-full"></div>
        </div>
        <div class="space-y-12">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-12 divide-y md:divide-y-0 md:divide-x divide-slate-100">
            <div class="text-center pt-8 md:pt-0">
              <h4 class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em] mb-3">Established</h4>
              <p class="text-4xl font-black text-slate-900 tracking-tighter">2025. 11</p>
              <p class="text-xs text-slate-500 mt-2 font-medium">서비스 런칭</p>
            </div>
            <div class="text-center pt-8 md:pt-0">
              <h4 class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em] mb-3">Version</h4>
              <p class="text-4xl font-black text-slate-900 tracking-tighter">V 1.0</p>
              <p class="text-xs text-slate-500 mt-2 font-medium">안정적인 서비스 제공</p>
            </div>
          </div>
          <div class="text-center space-y-4">
            <h4 class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em]">Our Developers</h4>
            <div class="flex flex-col items-center">
              <p class="text-2xl font-black text-slate-900 tracking-tight">SSAFY 14기 김대원, 장현준</p>
              <p class="text-sm text-slate-500 mt-1 font-medium">Creative Engineering Team</p>
            </div>
          </div>
          <div class="bg-slate-900 rounded-[2.5rem] p-10 text-white shadow-2xl relative overflow-hidden text-center group">
            <h4 class="text-[10px] font-bold text-blue-400 uppercase tracking-[0.2em] mb-4">Vision</h4>
            <p class="text-2xl font-bold leading-tight break-keep tracking-tight">
              "여행을 계획하고, 공유하고, <br /> 함께 만들어가는 플랫폼"
            </p>
          </div>
        </div>
        <button @click="showAboutModal = false" class="w-full mt-12 py-4 bg-slate-100 text-slate-900 rounded-2xl font-black text-sm hover:bg-slate-200 transition-all uppercase tracking-widest">Close</button>
      </div>
    </Modal>

    <!-- 파트너십 모달 -->
    <Modal :isOpen="showPartnershipModal" @close="showPartnershipModal = false" maxWidth="max-w-2xl">
      <div class="p-8">
        <div class="flex items-center gap-4 mb-10">
          <div class="p-4 bg-blue-600 rounded-2xl text-white shadow-xl shadow-blue-100">
            <Handshake class="w-8 h-8" />
          </div>
          <div>
            <span class="text-[10px] font-bold text-blue-600 uppercase tracking-[0.2em]">Partnership</span>
            <h2 class="text-3xl font-black text-slate-900 tracking-tighter">파트너십 안내</h2>
          </div>
        </div>
        <div class="space-y-8">
          <div class="text-center py-12 px-6 bg-slate-50 rounded-[2rem] border-2 border-dashed border-slate-200">
            <h3 class="text-xl font-bold text-slate-900 mb-4">TripPick과 함께 성장할 파트너를 기다립니다</h3>
            <p class="text-slate-500 font-medium leading-relaxed mb-8">
              관광지, 음식점, 숙박 시설 등 <br />
              여행자들에게 가치 있는 정보를 제공할 준비가 된 모든 분들과 함께하고 싶습니다.
            </p>
            <div class="inline-flex items-center gap-2 px-4 py-2 bg-blue-50 text-blue-600 rounded-full text-xs font-black uppercase tracking-widest">Coming Soon</div>
          </div>
          <div class="space-y-4">
            <h4 class="text-sm font-bold text-slate-900 ml-1">제휴 문의</h4>
            <div class="p-6 bg-white border border-slate-100 rounded-2xl shadow-sm flex items-center justify-between group hover:border-blue-200 transition-all">
              <div class="flex items-center gap-4">
                <div class="p-3 bg-slate-50 rounded-xl group-hover:bg-blue-50 transition-colors"><Mail class="w-5 h-5 text-slate-400 group-hover:text-blue-600" /></div>
                <span class="text-lg font-bold text-slate-700">2025trippick@gmail.com</span>
              </div>
              <button class="text-xs font-bold text-blue-600 hover:underline">복사하기</button>
            </div>
          </div>
        </div>
        <button @click="showPartnershipModal = false" class="w-full mt-10 py-4 bg-slate-900 text-white rounded-2xl font-bold hover:bg-slate-800 transition-all shadow-xl shadow-slate-200">확인</button>
      </div>
    </Modal>

    <!-- 쿠키 정책 모달 -->
    <Modal :isOpen="showCookieModal" @close="showCookieModal = false" maxWidth="max-w-3xl">
      <div class="flex flex-col h-[80vh]">
        <div class="p-8 border-b border-slate-100 shrink-0">
          <div class="flex items-center gap-3 mb-2">
            <Cookie class="w-5 h-5 text-amber-600" />
            <span class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em]">Privacy</span>
          </div>
          <h2 class="text-2xl font-black text-slate-900 tracking-tight">쿠키 정책</h2>
        </div>
        <div class="flex-1 overflow-y-auto p-8 text-slate-600 space-y-8 scrollbar-thin">
          <p class="leading-relaxed font-medium">TripPick(이하 "회사")는 웹사이트 운영을 위해 쿠키를 사용합니다. 본 쿠키 정책은 쿠키가 무엇이며, 어떻게 사용되고, 사용자가 어떻게 관리할 수 있는지 설명합니다.</p>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-3">1. 쿠키란 무엇인가요?</h3>
            <p class="leading-relaxed">쿠키는 웹사이트를 방문할 때 사용자의 기기에 저장되는 작은 텍스트 파일입니다. 이를 통해 웹사이트는 사용자의 방문 정보와 설정을 기억하여 더 빠르고 편리한 서비스 환경을 제공합니다.</p>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-4">2. 쿠키의 종류 및 사용 목적</h3>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div class="p-5 bg-slate-50 rounded-2xl border border-slate-100">
                <p class="font-bold text-slate-800 mb-2 flex items-center gap-2"><CheckCircle2 class="w-4 h-4 text-blue-500" /> 필수 쿠키</p>
                <p class="text-sm leading-relaxed text-slate-500 font-medium">로그인 유지 및 보안 등 서비스의 핵심 기능 수행에 반드시 필요합니다.</p>
              </div>
              <div class="p-5 bg-slate-50 rounded-2xl border border-slate-100">
                <p class="font-bold text-slate-800 mb-2 flex items-center gap-2"><Star class="w-4 h-4 text-amber-500" /> 기능 쿠키</p>
                <p class="text-sm leading-relaxed text-slate-500 font-medium">언어 설정, 지역 선택 등 사용자가 설정한 개인화된 정보를 기억합니다.</p>
              </div>
              <div class="p-5 bg-slate-50 rounded-2xl border border-slate-100">
                <p class="font-bold text-slate-800 mb-2 flex items-center gap-2"><TrendingUp class="w-4 h-4 text-green-500" /> 성능 쿠키</p>
                <p class="text-sm leading-relaxed text-slate-500 font-medium">방문자 수 집계 및 사용 패턴 분석을 통해 서비스 품질을 개선합니다.</p>
              </div>
              <div class="p-5 bg-slate-50 rounded-2xl border border-slate-100">
                <p class="font-bold text-slate-800 mb-2 flex items-center gap-2"><Map class="w-4 h-4 text-indigo-500" /> 마케팅 쿠키</p>
                <p class="text-sm leading-relaxed text-slate-500 font-medium">사용자의 관심사에 맞는 맞춤형 여행지 추천 및 이벤트를 제공합니다.</p>
              </div>
            </div>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-3">3. 쿠키 관리 및 거부 방법</h3>
            <div class="p-6 bg-slate-900 rounded-2xl text-slate-300 text-sm space-y-3">
              <div class="flex items-center justify-between border-b border-white/10 pb-2"><span class="font-bold text-white">Google Chrome</span><span class="text-xs">설정 > 개인정보 및 보안 > 쿠키</span></div>
              <div class="flex items-center justify-between border-b border-white/10 pb-2"><span class="font-bold text-white">Safari</span><span class="text-xs">환경설정 > 개인정보 보호 > 쿠키</span></div>
              <div class="flex items-center justify-between"><span class="font-bold text-white">Microsoft Edge</span><span class="text-xs">설정 > 쿠키 및 사이트 권한</span></div>
            </div>
            <p class="mt-4 text-sm text-red-500 font-medium flex items-start gap-2"><AlertCircle class="w-4 h-4 shrink-0 mt-0.5" />주의: 쿠키 저장을 거부할 경우 일부 서비스 이용에 제한이 있을 수 있습니다.</p>
          </section>
          <div class="pt-8 text-xs text-slate-400 font-medium"><p>시행일: 2025년 11월 1일</p><p class="mt-1">문의: 2025trippick@gmail.com</p></div>
        </div>
        <div class="p-6 border-t border-slate-50 shrink-0 bg-slate-50/50">
          <button @click="showCookieModal = false" class="w-full py-4 bg-slate-900 text-white rounded-2xl font-bold hover:bg-slate-800 transition-all shadow-xl">닫기</button>
        </div>
      </div>
    </Modal>

    <!-- 개인정보처리방침 모달 -->
    <Modal :isOpen="showPrivacyModal" @close="showPrivacyModal = false" maxWidth="max-w-3xl">
      <div class="flex flex-col h-[80vh]">
        <div class="p-8 border-b border-slate-100 shrink-0">
          <div class="flex items-center gap-3 mb-2">
            <ShieldCheck class="w-5 h-5 text-indigo-600" />
            <span class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em]">Security</span>
          </div>
          <h2 class="text-2xl font-black text-slate-900 tracking-tight">개인정보처리방침</h2>
        </div>
        <div class="flex-1 overflow-y-auto p-8 text-slate-600 space-y-8 scrollbar-thin">
          <p class="leading-relaxed font-medium">TripPick(이하 "회사")는 개인정보 보호법 제30조에 따라 정보주체의 개인정보를 보호하고 이와 관련한 고충을 신속하고 원활하게 처리할 수 있도록 다음과 같이 개인정보 처리방침을 수립·공개합니다.</p>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-4 flex items-center gap-2"><span class="w-1.5 h-1.5 bg-indigo-500 rounded-full"></span>1. 수집하는 개인정보 항목</h3>
            <div class="space-y-4 ml-3">
              <div class="bg-slate-50 p-5 rounded-2xl border border-slate-100">
                <p class="font-bold text-slate-800 mb-2">① 회원가입 시 수집 항목</p>
                <ul class="text-sm space-y-1"><li>• 필수항목: 이메일 주소, 비밀번호, 닉네임</li><li>• 선택항목: 프로필 사진, 관심 여행지</li></ul>
              </div>
              <div class="bg-slate-50 p-5 rounded-2xl border border-slate-100">
                <p class="font-bold text-slate-800 mb-2">② 서비스 이용 시 수집 항목</p>
                <ul class="text-sm space-y-1"><li>• 여행 계획 정보 (목적지, 일정, 예산 등)</li><li>• 게시글, 댓글, 좋아요 등 커뮤니티 활동 정보</li><li>• 서비스 이용 기록, 접속 로그, IP 주소, 기기 정보</li></ul>
              </div>
              <div class="bg-blue-50 p-5 rounded-2xl border border-blue-100">
                <p class="font-bold text-blue-900 mb-2">③ 위치 정보</p>
                <p class="text-sm text-blue-800 leading-relaxed">핫플레이스 추천 서비스 이용 시 사용자의 동의를 받은 후 현재 위치 정보를 수집합니다.</p>
              </div>
            </div>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-4 flex items-center gap-2"><span class="w-1.5 h-1.5 bg-indigo-500 rounded-full"></span>2. 개인정보 수집 및 이용 목적</h3>
            <ul class="grid grid-cols-1 md:grid-cols-2 gap-3 text-sm font-medium">
              <li class="p-3 border border-slate-100 rounded-xl bg-white shadow-sm">• 서비스 제공 및 커뮤니티 운영</li>
              <li class="p-3 border border-slate-100 rounded-xl bg-white shadow-sm">• 회원 관리 및 부정 이용 방지</li>
              <li class="p-3 border border-slate-100 rounded-xl bg-white shadow-sm">• 서비스 개선을 위한 통계 분석</li>
              <li class="p-3 border border-slate-100 rounded-xl bg-white shadow-sm">• 고객 지원 및 고충 처리</li>
            </ul>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-4 flex items-center gap-2"><span class="w-1.5 h-1.5 bg-indigo-500 rounded-full"></span>3. 개인정보의 보유 및 이용 기간</h3>
            <p class="mb-4">회원 탈퇴 즉시 파기하는 것을 원칙으로 하되, 관련 법령에 따라 아래 정보는 일정 기간 보존합니다.</p>
            <div class="overflow-hidden border border-slate-100 rounded-xl">
              <table class="w-full text-sm text-left">
                <thead class="bg-slate-50 text-slate-500 font-bold"><tr><th class="px-4 py-2 border-b">보존 항목</th><th class="px-4 py-2 border-b">보존 기간</th></tr></thead>
                <tbody class="divide-y divide-slate-100">
                  <tr><td class="px-4 py-3">계약 또는 청약철회 기록</td><td class="px-4 py-3">5년</td></tr>
                  <tr><td class="px-4 py-3">소비자 불만 또는 분쟁처리</td><td class="px-4 py-3">3년</td></tr>
                  <tr><td class="px-4 py-3">서비스 방문 기록 (로그)</td><td class="px-4 py-3">3개월</td></tr>
                </tbody>
              </table>
            </div>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-4 flex items-center gap-2"><span class="w-1.5 h-1.5 bg-indigo-500 rounded-full"></span>4. 이용자의 권리 및 안전 조치</h3>
            <p class="leading-relaxed">이용자는 언제든지 자신의 개인정보 열람, 정정, 삭제 및 처리 정지를 요구할 수 있으며, 마이페이지를 통해 직접 행사하실 수 있습니다. 회사는 데이터 암호화 및 최신 보안 시스템을 통해 이용자의 정보를 안전하게 관리하고 있습니다.</p>
          </section>
          <div class="pt-8 text-xs text-slate-400 font-medium"><p>시행일: 본 방침은 2025년 11월 1일부터 시행됩니다.</p><p class="mt-1">개인정보 보호책임자: TripPick Official Team (2025trippick@gmail.com)</p></div>
        </div>
        <div class="p-6 border-t border-slate-50 shrink-0 bg-slate-50/50">
          <button @click="showPrivacyModal = false" class="w-full py-4 bg-indigo-600 text-white rounded-2xl font-bold hover:bg-indigo-700 transition-all shadow-xl shadow-indigo-100">확인하였습니다</button>
        </div>
      </div>
    </Modal>

    <!-- 이용약관 모달 -->
    <Modal :isOpen="showTermsModal" @close="showTermsModal = false" maxWidth="max-w-3xl">
      <div class="flex flex-col h-[80vh]">
        <div class="p-8 border-b border-slate-100 shrink-0">
          <div class="flex items-center gap-3 mb-2">
            <CheckCircle2 class="w-5 h-5 text-blue-600" />
            <span class="text-[10px] font-bold text-slate-400 uppercase tracking-[0.2em]">Legal</span>
          </div>
          <h2 class="text-2xl font-black text-slate-900 tracking-tight">이용약관</h2>
        </div>
        <div class="flex-1 overflow-y-auto p-8 text-slate-600 space-y-8 scrollbar-thin">
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-3">제1조 (목적)</h3>
            <p class="leading-relaxed">본 약관은 TripPick(이하 "회사")이 제공하는 여행 플래너 서비스(이하 "서비스")의 이용과 관련하여 회사와 이용자의 권리, 의무 및 책임사항, 기타 필요한 사항을 규정함을 목적으로 합니다.</p>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-3">제2조 (정의)</h3>
            <ul class="space-y-2 list-disc ml-5">
              <li>"서비스"란 회사가 제공하는 여행 계획, 공유, 협업 플랫폼을 의미합니다.</li>
              <li>"회원"이란 본 약관에 동의하고 회사와 이용계약을 체결한 자를 말합니다.</li>
              <li>"여행 플랜"이란 회원이 작성한 여행 일정, 장소, 예산 등의 정보를 포함한 데이터를 의미합니다.</li>
              <li>"Fork"란 다른 회원의 여행 플랜을 복사하여 자신의 플랜으로 가져오는 기능을 의미합니다.</li>
            </ul>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-3">제3조 (서비스의 제공)</h3>
            <p class="mb-2">회사는 다음과 같은 서비스를 제공합니다:</p>
            <ul class="bg-slate-50 p-4 rounded-xl space-y-1 text-sm font-medium"><li>• 여행 계획 작성 및 관리</li><li>• 여행 플랜 공유 및 커뮤니티</li><li>• 위치 기반 핫플레이스 추천</li><li>• 다른 회원의 여행 플랜 Fork 기능</li><li>• 협업자 초대 및 공동 작성</li></ul>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-3">제4조 (회원가입)</h3>
            <p class="leading-relaxed">이용자가 약관의 내용에 동의하고 회사가 정한 절차에 따라 가입신청을 완료함으로써 체결됩니다. 회사는 타인 정보 도용, 허위 정보 기재 등의 경우 가입을 거부할 수 있습니다.</p>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-3">제5조 (회원탈퇴 및 자격 상실)</h3>
            <p class="leading-relaxed">회원은 언제든지 탈퇴를 요청할 수 있으며, 회사는 즉시 처리합니다. 단, 타인 정보 도용이나 서비스 방해 행위 시 회사는 자격을 제한하거나 정지시킬 수 있습니다.</p>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-3">제6조 (서비스 이용)</h3>
            <p class="leading-relaxed">서비스는 연중무휴 24시간 제공을 원칙으로 하되, 시스템 점검 시 일시 중단될 수 있습니다. 회원은 허위 내용 등록이나 지적재산권 침해 행위를 해서는 안 됩니다.</p>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-3">제7조 (저작권 및 게시물)</h3>
            <div class="space-y-3 bg-blue-50/50 p-5 rounded-2xl border border-blue-100/50">
              <p class="font-bold text-blue-900">• 게시물의 저작권은 회원에게 귀속됩니다.</p>
              <p class="text-sm leading-relaxed text-blue-800">회원이 서비스 내에 게시하는 게시물은 다른 회원이 <strong>Fork 기능을 통해 복사</strong>할 수 있으며, 이는 서비스의 핵심 기능임을 이해하고 동의합니다. Fork된 게시물에는 원작자 정보가 유지됩니다.</p>
            </div>
          </section>
          <section>
            <h3 class="text-lg font-bold text-slate-900 mb-3">제8조 (면책조항)</h3>
            <p class="leading-relaxed">회사는 천재지변, 서비스 점검, 회원의 귀책사유로 인한 장애 및 게재된 정보의 신뢰도에 대해서는 책임을 지지 않습니다. 회원 간의 거래 및 분쟁은 회사의 책임 범위에서 제외됩니다.</p>
          </section>
          <div class="pt-8 text-xs text-slate-400 font-medium"><p>시행일: 본 약관은 2025년 11월 1일부터 시행됩니다.</p><p class="mt-1">문의: 2025trippick@gmail.com</p></div>
        </div>
        <div class="p-6 border-t border-slate-50 shrink-0 bg-slate-50/50">
          <button @click="showTermsModal = false" class="w-full py-4 bg-slate-900 text-white rounded-2xl font-bold hover:bg-slate-800 transition-all shadow-xl shadow-slate-200">확인하였습니다</button>
        </div>
      </div>
    </Modal>

    <!-- 문의 / 피드백 모달 -->
    <Modal :isOpen="showEmailModal" @close="showEmailModal = false">
      <div class="p-8">
        <div class="bg-white p-2 rounded-3xl w-full text-slate-900">
          <h3 class="text-xl font-black mb-4 tracking-tight text-center">문의 / 피드백</h3>
          <div class="bg-slate-50 p-6 rounded-2xl text-center border border-slate-100 mb-6">
            <p class="text-blue-600 font-bold text-lg">2025trippick@gmail.com</p>
          </div>
          <button @click="showEmailModal = false" class="w-full py-3 bg-slate-900 text-white rounded-xl font-bold hover:bg-slate-800 transition-all shadow-lg">닫기</button>
        </div>
      </div>
    </Modal>
  </footer>
</template>