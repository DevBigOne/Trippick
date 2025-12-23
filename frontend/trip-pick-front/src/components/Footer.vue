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
  <footer
    class="bg-gradient-to-br from-gray-900 via-gray-800 to-gray-900 text-gray-300 mt-20"
  >
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-8 mb-8">
        <!-- About Section -->
        <div>
          <div
            class="flex items-center gap-2 mb-4 cursor-pointer"
            @click="$emit('navigate', 'home')"
          >
            <div
              class="w-10 h-10 bg-gradient-to-br from-blue-500 to-purple-600 rounded-lg flex items-center justify-center shadow-md"
            >
              <Map class="w-6 h-6 text-white" />
            </div>
            <h3
              class="text-xl bg-gradient-to-r from-blue-400 to-purple-400 bg-clip-text text-transparent font-bold"
            >
              TripPick
            </h3>
          </div>
          <p class="text-sm text-gray-400 mb-4">
            당신의 완벽한 여행을 계획하고, 공유하고, 함께 만들어가는 여행 플래너
            플랫폼
          </p>
          <div class="flex items-center gap-2 text-sm">
            <Mail class="w-4 h-4" />
            <a
              href="#"
              @click.prevent="showEmailModal = true"
              class="hover:text-purple-400 transition-colors"
            >
              2025trippick@gmail.com
            </a>
          </div>
        </div>

        <!-- Services -->
        <div>
          <h4 class="text-white font-semibold mb-4">서비스</h4>
          <ul class="space-y-2 text-sm">
            <li>
              <button
                @click="$emit('navigate', 'planner')"
                class="hover:text-purple-400 transition-colors text-left"
              >
                여행 플래너
              </button>
            </li>
            <li>
              <button
                @click="$emit('navigate', 'community')"
                class="hover:text-purple-400 transition-colors text-left"
              >
                커뮤니티
              </button>
            </li>
            <li>
              <button
                @click="$emit('navigate', 'home')"
                class="hover:text-purple-400 transition-colors text-left"
              >
                핫플레이스
              </button>
            </li>
          </ul>
        </div>

        <!-- Support -->
        <div>
          <h4 class="text-white font-semibold mb-4">고객지원</h4>
          <ul class="space-y-2 text-sm">
            <li>
              <button
                @click="$emit('navigate', 'NoticePage')"
                class="hover:text-purple-400 transition-colors text-left"
              >
                공지사항
              </button>
            </li>
            <li>
              <button
                @click="$emit('navigate', 'UserGuidePage')"
                class="hover:text-purple-400 transition-colors text-left"
              >
                사용 가이드
              </button>
            </li>
            <li>
              <button
                @click="showEmailModal = true"
                class="hover:text-purple-400 transition-colors text-left"
              >
                피드백 / 문의하기
              </button>
            </li>
          </ul>
        </div>

        <!-- Company -->
        <div>
          <h4 class="text-white font-semibold mb-4">회사</h4>
          <ul class="space-y-2 text-sm">
            <li>
              <button
                @click="showAboutModal = true"
                class="hover:text-purple-400 transition-colors text-left"
              >
                회사 소개
              </button>
            </li>
            <li>
              <button
                @click="showPartnershipModal = true"
                class="hover:text-purple-400 transition-colors text-left"
              >
                파트너십
              </button>
            </li>
          </ul>
        </div>
      </div>

      <div class="border-t border-gray-700 my-8"></div>

      <div class="flex flex-col md:flex-row justify-between items-center gap-4">
        <div class="text-sm text-gray-400">
          <p>© {{ currentYear }} TripPick. All rights reserved.</p>
          <p class="flex items-center gap-1 mt-1">
            Made with <Heart class="w-4 h-4 text-red-500 fill-red-500" /> for
            travelers
          </p>
        </div>

        <div class="flex gap-6 text-sm">
          <a
            href="#"
            class="hover:text-purple-400 transition-colors"
            @click.prevent="showTermsModal = true"
            >이용약관</a
          >
          <a
            href="#"
            class="hover:text-purple-400 transition-colors"
            @click.prevent="showPrivacyModal = true"
            >개인정보처리방침</a
          >
          <a
            href="#"
            class="hover:text-purple-400 transition-colors"
            @click.prevent="showCookieModal = true"
            >쿠키 정책</a
          >
        </div>

        <div class="flex gap-4">
          <a
            href="#"
            class="w-10 h-10 bg-gray-800 rounded-full flex items-center justify-center hover:bg-gradient-to-br hover:from-pink-500 hover:to-purple-600 transition-all"
          >
            <Instagram class="w-5 h-5" />
          </a>
          <a
            href="#"
            class="w-10 h-10 bg-gray-800 rounded-full flex items-center justify-center hover:bg-gradient-to-br hover:from-blue-600 hover:to-blue-500 transition-all"
          >
            <Facebook class="w-5 h-5" />
          </a>
          <a
            href="#"
            class="w-10 h-10 bg-gray-800 rounded-full flex items-center justify-center hover:bg-gradient-to-br hover:from-sky-500 hover:to-blue-500 transition-all"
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
