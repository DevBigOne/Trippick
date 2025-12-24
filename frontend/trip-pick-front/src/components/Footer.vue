<script setup lang="ts">
import {
  Map,
  Mail,
  Heart,
  Instagram,
  Facebook,
  Twitter,
} from "lucide-vue-next";
import { ref } from "vue";

const emit = defineEmits<{
  (e: "navigate", page: string): void;
}>();

const currentYear = new Date().getFullYear();
const showEmailModal = ref(false);
const showAboutModal = ref(false);
const showPartnershipModal = ref(false);
const showTermsModal = ref(false);
const showPrivacyModal = ref(false);
const showCookieModal = ref(false);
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
            <h3
              class="text-2xl font-black tracking-tighter text-white"
            >
              TripPick
            </h3>
          </div>
          <p class="text-sm leading-relaxed mb-6">
            당신의 완벽한 여행을 계획하고, 공유하고, <br />
            함께 만들어가는 프리미엄 여행 플랫폼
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
            <li>
              <button
                @click="$emit('navigate', 'planner')"
                class="hover:text-white transition-colors text-left"
              >
                여행 플래너
              </button>
            </li>
            <li>
              <button
                @click="$emit('navigate', 'community')"
                class="hover:text-white transition-colors text-left"
              >
                커뮤니티
              </button>
            </li>
            <li>
              <button
                @click="$emit('navigate', 'home')"
                class="hover:text-white transition-colors text-left"
              >
                핫플레이스
              </button>
            </li>
          </ul>
        </div>

        <!-- Support -->
        <div>
          <h4 class="text-white font-bold mb-6 text-sm uppercase tracking-wider">Support</h4>
          <ul class="space-y-3 text-sm">
            <li>
              <button
                @click="$emit('navigate', 'NoticePage')"
                class="hover:text-white transition-colors text-left"
              >
                공지사항
              </button>
            </li>
            <li>
              <button
                @click="$emit('navigate', 'UserGuidePage')"
                class="hover:text-white transition-colors text-left"
              >
                사용 가이드
              </button>
            </li>
            <li>
              <button
                @click="showEmailModal = true"
                class="hover:text-white transition-colors text-left"
              >
                피드백 / 문의하기
              </button>
            </li>
          </ul>
        </div>

        <!-- Company -->
        <div>
          <h4 class="text-white font-bold mb-6 text-sm uppercase tracking-wider">Company</h4>
          <ul class="space-y-3 text-sm">
            <li>
              <button
                @click="showAboutModal = true"
                class="hover:text-white transition-colors text-left"
              >
                회사 소개
              </button>
            </li>
            <li>
              <button
                @click="showPartnershipModal = true"
                class="hover:text-white transition-colors text-left"
              >
                파트너십
              </button>
            </li>
          </ul>
        </div>
      </div>

      <div class="border-t border-slate-800 pt-8 flex flex-col md:flex-row justify-between items-center gap-6">
        <div class="text-sm">
          <p>© {{ currentYear }} TripPick. All rights reserved.</p>
        </div>

        <div class="flex gap-8 text-sm font-medium">
          <a
            href="#"
            class="hover:text-white transition-colors"
            @click.prevent="showTermsModal = true"
            >이용약관</a
          >
          <a
            href="#"
            class="hover:text-white transition-colors"
            @click.prevent="showPrivacyModal = true"
            >개인정보처리방침</a
          >
          <a
            href="#"
            class="hover:text-white transition-colors"
            @click.prevent="showCookieModal = true"
            >쿠키 정책</a
          >
        </div>

        <div class="flex gap-4">
          <a
            href="#"
            class="w-10 h-10 rounded-full flex items-center justify-center bg-slate-800 hover:bg-slate-700 text-slate-400 hover:text-white transition-all"
          >
            <Instagram class="w-5 h-5" />
          </a>
          <a
            href="#"
            class="w-10 h-10 rounded-full flex items-center justify-center bg-slate-800 hover:bg-slate-700 text-slate-400 hover:text-white transition-all"
          >
            <Facebook class="w-5 h-5" />
          </a>
          <a
            href="#"
            class="w-10 h-10 rounded-full flex items-center justify-center bg-slate-800 hover:bg-slate-700 text-slate-400 hover:text-white transition-all"
          >
            <Twitter class="w-5 h-5" />
          </a>
        </div>
      </div>
    </div>

    <!-- Modals would go here (simplified for now) -->
    <div
      v-if="showEmailModal"
      class="fixed inset-0 z-[100] flex items-center justify-center bg-black/50"
      @click.self="showEmailModal = false"
    >
      <div class="bg-white p-6 rounded-lg max-w-md w-full text-gray-900">
        <h3 class="text-lg font-bold mb-4">문의 / 피드백</h3>
        <p class="mb-4">2025trippick@gmail.com</p>
        <button
          @click="showEmailModal = false"
          class="px-4 py-2 bg-gray-200 rounded"
        >
          닫기
        </button>
      </div>
    </div>
  </footer>
</template>
